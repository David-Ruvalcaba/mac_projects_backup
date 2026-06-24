"""Simple concurrent load testing script for a single HTTPS endpoint.

Usage example:
    python load_test.py --requests 100 --concurrency 10
"""
import argparse
import json
import logging
import ssl
import sys
import time
from collections import Counter
from concurrent.futures import ThreadPoolExecutor, as_completed
from http.client import HTTPSConnection
from typing import Dict, Optional
from urllib.parse import urlparse

DEFAULT_URL = "https://dsiservices-dev.ulta.lcl/innovation/api/dsi/v1/recommendations"
DEFAULT_HEADERS = {
    "x-api-key": "7nvDL4dQB6q385KrenKEWzJkGRMTaBeZ",
    "Content-Type": "application/json",
}
DEFAULT_BODY = {
    "cookie_id": "00048b62-c598-4811-9c8a-23387746db27",
    "meta": {
        "GTI": "52d5653c-1a98-46de-924d-a74c4cd30db9"
    },
    "context": {
        "filter_type": "price",
        "filter_value": [
            "50.00",
            "55.00"
        ]
    },
    "basket_skus": [
        "2237085"
    ],
    "brand_limit": "",
    "mct_limit": "",
    "primary_sku": "null",
    "algo": "QUAZI_RECS_TOP_SOLD",
    "placement": "PDP"
}


class RequestResult:
    __slots__ = ("ok", "status", "elapsed", "error", "body")

    def __init__(
        self,
        ok: bool,
        status: Optional[int],
        elapsed: float,
        error: Optional[str],
        body: Optional[str],
    ):
        self.ok = ok
        self.status = status
        self.elapsed = elapsed
        self.error = error
        self.body = body


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Send concurrent POST requests to an HTTPS endpoint.")
    parser.add_argument("--url", default=DEFAULT_URL, help="Target HTTPS URL. Default: %(default)s")
    parser.add_argument("--requests", "-n", type=int, default=20, help="Total number of requests to send.")
    parser.add_argument("--concurrency", "-c", type=int, default=5, help="Number of requests to send in parallel.")
    parser.add_argument("--timeout", type=float, default=10.0, help="Per-request timeout in seconds.")
    parser.add_argument("--no-verify", action="store_true", help="Disable TLS certificate verification.")
    parser.add_argument("--headers", help="JSON file with headers to merge with defaults.")
    parser.add_argument("--body", help="JSON file containing the request payload.")
    parser.add_argument("--verbose", "-v", action="store_true", help="Print individual request outcomes.")
    parser.add_argument("--log-file", default="load_test.log", help="Path to log file for per-request details.")
    return parser.parse_args()


def build_ssl_context(verify: bool) -> ssl.SSLContext:
    if verify:
        return ssl.create_default_context()

    # Use unverified context to mimic curl's -k flag behaviour.
    if hasattr(ssl, "_create_unverified_context"):
        context = ssl._create_unverified_context()
        context.check_hostname = False
        context.verify_mode = ssl.CERT_NONE
        return context

    context = ssl.SSLContext(ssl.PROTOCOL_TLS_CLIENT)
    context.check_hostname = False
    context.verify_mode = ssl.CERT_NONE
    return context


def prepare_payload(args: argparse.Namespace) -> bytes:
    payload = DEFAULT_BODY
    if args.body:
        with open(args.body, "r", encoding="utf-8") as f:
            payload = json.load(f)
    return json.dumps(payload).encode("utf-8")


def prepare_headers(args: argparse.Namespace) -> Dict[str, str]:
    headers = dict(DEFAULT_HEADERS)
    if args.headers:
        with open(args.headers, "r", encoding="utf-8") as f:
            override = json.load(f)
            if not isinstance(override, dict):
                raise ValueError("Headers JSON must be an object of key/value pairs.")
            headers.update({str(k): str(v) for k, v in override.items()})
    return headers


def configure_logging(log_file: str) -> None:
    logging.basicConfig(
        filename=log_file,
        level=logging.INFO,
        format="%(asctime)s %(levelname)s %(message)s",
        encoding="utf-8",
        force=True,
    )


def decode_body(raw_body: bytes, response) -> str:
    try:
        charset = response.headers.get_content_charset()
    except Exception:  # noqa: BLE001 - headers lookup failure should not abort logging
        charset = None
    encoding = charset or "utf-8"
    return raw_body.decode(encoding, errors="replace")


def send_request(
    parsed,
    headers: Dict[str, str],
    body: bytes,
    timeout: float,
    context: ssl.SSLContext,
) -> RequestResult:
    host = parsed.hostname
    if not host:
        return RequestResult(False, None, 0.0, "Invalid URL: missing hostname")

    port = parsed.port or 443
    target_path = parsed.path or "/"
    if parsed.query:
        target_path = f"{target_path}?{parsed.query}"

    start = time.perf_counter()
    conn = HTTPSConnection(host, port=port, timeout=timeout, context=context)
    try:
        conn.request("POST", target_path, body=body, headers=headers)
        response = conn.getresponse()
        raw_body = response.read()
        elapsed = time.perf_counter() - start
        body_text = decode_body(raw_body, response)
        return RequestResult(True, response.status, elapsed, None, body_text)
    except Exception as exc:  # noqa: BLE001 broad exception is acceptable here
        return RequestResult(False, None, time.perf_counter() - start, repr(exc), None)
    finally:
        conn.close()


def validate_args(args: argparse.Namespace) -> None:
    if args.requests < 1:
        raise ValueError("--requests must be at least 1")
    if args.concurrency < 1:
        raise ValueError("--concurrency must be at least 1")

    parsed = urlparse(args.url)
    if parsed.scheme != "https":
        raise ValueError("Only HTTPS URLs are supported.")


def main() -> int:
    args = parse_args()
    try:
        validate_args(args)
    except ValueError as err:
        print(f"Invalid arguments: {err}", file=sys.stderr)
        return 2

    parsed_url = urlparse(args.url)
    body = prepare_payload(args)
    headers = prepare_headers(args)
    context = build_ssl_context(not args.no_verify)
    configure_logging(args.log_file)

    concurrency = min(args.concurrency, args.requests)
    if concurrency != args.concurrency:
        print(
            f"Adjusting concurrency to {concurrency} to match total request count.",
            file=sys.stderr,
        )
    if args.no_verify:
        warning_msg = "TLS certificate verification disabled (--no-verify)."
        print(warning_msg, file=sys.stderr)
        logging.warning(warning_msg)
        if hasattr(ssl, "_create_unverified_context") and hasattr(ssl, "_create_default_https_context"):
            ssl._create_default_https_context = ssl._create_unverified_context
            logging.debug("Global default HTTPS context overridden for this run.")
    logging.info(
        "Starting load test url=%s total_requests=%d concurrency=%d",
        args.url,
        args.requests,
        concurrency,
    )

    successes = 0
    failures = 0
    status_counter: Counter[int] = Counter()
    latencies = []

    start = time.perf_counter()
    with ThreadPoolExecutor(max_workers=concurrency) as executor:
        futures = [
            executor.submit(
                send_request,
                parsed_url,
                headers,
                body,
                args.timeout,
                context,
            )
            for _ in range(args.requests)
        ]
        for idx, future in enumerate(as_completed(futures), start=1):
            result = future.result()
            if result.ok:
                successes += 1
                status_counter[result.status] += 1
                latencies.append(result.elapsed)
                logging.info(
                    "request=%d/%d status=%s latency_ms=%.2f body=%s",
                    idx,
                    args.requests,
                    result.status,
                    result.elapsed * 1000,
                    result.body,
                )
                if args.verbose:
                    print(f"[{idx}/{args.requests}] status={result.status} latency={result.elapsed*1000:.1f}ms")
            else:
                failures += 1
                logging.error(
                    "request=%d/%d latency_ms=%.2f error=%s",
                    idx,
                    args.requests,
                    result.elapsed * 1000,
                    result.error,
                )
                if args.verbose:
                    print(f"[{idx}/{args.requests}] ERROR {result.error}")

    total_time = time.perf_counter() - start

    print("\nLoad test complete")
    print(f"Total requests: {args.requests}")
    print(f"Successes: {successes}")
    print(f"Failures: {failures}")

    if successes:
        avg_latency = sum(latencies) / successes
        fastest = min(latencies)
        slowest = max(latencies)
        print(f"Average latency: {avg_latency*1000:.2f} ms")
        print(f"Fastest request: {fastest*1000:.2f} ms")
        print(f"Slowest request: {slowest*1000:.2f} ms")
        print("Status codes:")
        for status, count in status_counter.most_common():
            print(f"  {status}: {count}")

    print(f"Total wall time: {total_time:.2f} s")
    if total_time > 0:
        print(f"Throughput: {args.requests / total_time:.2f} req/s")

    if failures:
        print("Some requests failed. Re-run with --verbose for details.")
        logging.warning("Run completed with %d failures", failures)
        return 1

    logging.info("Run completed successfully")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except KeyboardInterrupt:
        print("Interrupted by user", file=sys.stderr)
        sys.exit(130)
