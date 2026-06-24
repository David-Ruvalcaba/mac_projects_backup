package PDTrackingApp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);

        sharedPreferences = getSharedPreferences("PDTracking", MODE_PRIVATE);

        // Setup screen
        setupScreen();

        // Daily usage screen
        dailyUsageScreen();

        // Supply screen
        supplyScreen();
    }

    private void setupScreen() {
        EditText bag1_5_5L = findViewById(R.id.bag_1_5_5L);
        EditText bag2_5_5L = findViewById(R.id.bag_2_5_5L);
        EditText bag1_5_3L = findViewById(R.id.bag_1_5_3L);
        EditText bag2_5_3L = findViewById(R.id.bag_2_5_3L);
        EditText bag7_5_2L = findViewById(R.id.bag_7_5_2L);
        Button saveButton = findViewById(R.id.save_button);

        saveButton.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putInt("bag_1_5_5L", Integer.parseInt(bag1_5_5L.getText().toString()));
            editor.putInt("bag_2_5_5L", Integer.parseInt(bag2_5_5L.getText().toString()));
            editor.putInt("bag_1_5_3L", Integer.parseInt(bag1_5_3L.getText().toString()));
            editor.putInt("bag_2_5_3L", Integer.parseInt(bag2_5_3L.getText().toString()));
            editor.putInt("bag_7_5_2L", Integer.parseInt(bag7_5_2L.getText().toString()));
            editor.apply();
        });
    }

    private void dailyUsageScreen() {
        setContentView(R.layout.activity_daily_view);
        
        EditText usageBag2_5_5L = findViewById(R.id.daily_usage_bag_2_5_5L);
        EditText usageBag1_5_3L = findViewById(R.id.daily_usage_bag_1_5_3L);
        EditText usageBag7_5_2L = findViewById(R.id.daily_usage_bag_7_5_2L);
        Button submitUsageButton = findViewById(R.id.submit_usage_button);

        submitUsageButton.setOnClickListener(v -> {
            int usedBag2_5_5L = Integer.parseInt(usageBag2_5_5L.getText().toString());
            int usedBag1_5_3L = Integer.parseInt(usageBag1_5_3L.getText().toString());
            int usedBag7_5_2L = Integer.parseInt(usageBag7_5_2L.getText().toString());

            SharedPreferences.Editor editor = sharedPreferences.edit();
            int currentBag2_5_5L = sharedPreferences.getInt("bag_2_5_5L", 0);
            int currentBag1_5_3L = sharedPreferences.getInt("bag_1_5_3L", 0);
            int currentBag7_5_2L = sharedPreferences.getInt("bag_7_5_2L", 0);

            editor.putInt("bag_2_5_5L", currentBag2_5_5L - usedBag2_5_5L);
            editor.putInt("bag_1_5_3L", currentBag1_5_3L - usedBag1_5_3L);
            editor.putInt("bag_7_5_2L", currentBag7_5_2L - usedBag7_5_2L);
            editor.apply();
        });
    }

    private void supplyScreen() {
        setContentView(R.layout.activity_supply);
        
        TextView supplyBag1_5_5L = findViewById(R.id.supply_bag_1_5_5L);
        TextView supplyBag2_5_5L = findViewById(R.id.supply_bag_2_5_5L);
        TextView supplyBag1_5_3L = findViewById(R.id.supply_bag_1_5_3L);
        TextView supplyBag2_5_3L = findViewById(R.id.supply_bag_2_5_3L);
        TextView supplyBag7_5_2L = findViewById(R.id.supply_bag_7_5_2L);
        Button refreshSupplyButton = findViewById(R.id.refresh_supply_button);

        refreshSupplyButton.setOnClickListener(v -> {
            int currentBag1_5_5L = sharedPreferences.getInt("bag_1_5_5L", 0);
            int currentBag2_5_5L = sharedPreferences.getInt("bag_2_5_5L", 0);
            int currentBag1_5_3L = sharedPreferences.getInt("bag_1_5_3L", 0);
            int currentBag2_5_3L = sharedPreferences.getInt("bag_2_5_3L", 0);
            int currentBag7_5_2L = sharedPreferences.getInt("bag_7_5_2L", 0);

            supplyBag1_5_5L.setText("1.5% 5L solution bags: " + currentBag1_5_5L);
            supplyBag2_5_5L.setText("2.5% 5L solution bags: " + currentBag2_5_5L);
            supplyBag1_5_3L.setText("1.5% 3L solution bags: " + currentBag1_5_3L);
            supplyBag2_5_3L.setText("2.5% 3L solution bags: " + currentBag2_5_3L);
            supplyBag7_5_2L.setText("7.5% 2L solution bags: " + currentBag7_5_2L);
        });
    }
}
