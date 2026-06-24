#include <SFML/Graphics.hpp>
#include <iostream>
#include <vector>

// Structure to represent a card
struct Card {
    std::string rank;
    std::string suit;
    sf::FloatRect bounds; // Added member to store the bounds of the card
};

// Function to initialize a deck of cards
std::vector<Card> initializeDeck() {
    std::vector<Card> deck;
    std::string ranks[] = { "Ace", "2", "3", "4", "5", "6", "7", "8", "9", "10", "Jack", "Queen", "King" };
    std::string suits[] = { "Spades", "Hearts", "Diamonds", "Clubs" };

    for (const auto& suit : suits) {
        for (const auto& rank : ranks) {
            deck.push_back({ rank, suit });
        }
    }

    return deck;
}

int main() {
    // Create the window
    sf::RenderWindow window(sf::VideoMode(1920, 1080), "Card Rendering Example");

    // Load card textures (replace with actual card images)
    sf::Texture cardTexture;
    if (!cardTexture.loadFromFile("/Users/davidruvalcaba/Desktop/Personal/Projects/testSFML2/src/dmg.png")) {
        std::cout << "Failed to load card texture!" << std::endl;
        return -1;
    }

    // Initialize the deck
    std::vector<Card> deck = initializeDeck();

    // Main loop
    while (window.isOpen()) {
        // Process events
        sf::Event event;
        while (window.pollEvent(event)) {
            if (event.type == sf::Event::Closed)
                window.close();
            else if (event.type == sf::Event::MouseButtonPressed) {
                if (event.mouseButton.button == sf::Mouse::Left) {
                    // Check if a card was clicked
                    sf::Vector2i mousePos = sf::Mouse::getPosition(window);
                    for (const auto& card : deck) {
                        if (card.bounds.contains(static_cast<float>(mousePos.x), static_cast<float>(mousePos.y))) {
                            std::cout << "Clicked card: " << card.rank << " of " << card.suit << std::endl;
                            break; // Only handle the top-most card if multiple cards overlap
                        }
                    }
                }
            }
        }

        // Clear the window
        window.clear();

        // Render cards
        float x = 20.0f;
        float y = 20.0f;
        float cardSpacing = 20.0f;

        for (auto& card : deck) {
            // Create a sprite for the card
            sf::Sprite cardSprite(cardTexture);
            cardSprite.setPosition(x, y);

            // Update the bounds of the card
            card.bounds = cardSprite.getGlobalBounds();

            // Render the card sprite
            window.draw(cardSprite);

            // Update positions for the next card
            x += cardSprite.getGlobalBounds().width + cardSpacing;
            if (x + cardSprite.getGlobalBounds().width + cardSpacing > window.getSize().x) {
                x = 20.0f;
                y += cardSprite.getGlobalBounds().height + cardSpacing;
            }
        }

        // Display the window
        window.display();
    }

    return 0;
}
