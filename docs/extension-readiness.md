*** Extension Readiness ***

** Which extension would your design support best? **

**Adding a new card effect**

The Card.Rank enum declares three abstract methods: createEffect, basePoints, and toCode, that every rank must implement. Adding a new card means implementing these methods, describing what the card does in another ???Effect class and then expanding the definition of isLegal if the card also updates the game rules. 

**  Where would that change be implemented? **

1. src/Card.java - add a new constant to Rank with createEffect, basePoint, and toCode bodies.
2. src/SwapEffect.java (new file) — implement CardEffect.apply() with the desired rule logic against GameState.
3. src/GameController.java, constructDeck() — add one deck.add(new Card(...)) line per copy of the new card.
4. src/Main.java isLegal - Add a new legality clause if the card has custom legality rules.


** What part of your design still makes change difficult? **

Bot strategy is not behind an interface. chooseBotCard and chooseBotColor are static methods on GameController. Swapping in a smarter bot, or running multiple strategies head-to-head, requires modifying the controller rather than injecting a different strategy object.

calledColor is a raw String. Using an enum or a small value object would make that cleaner.

GameState fields are package-private. Any class in the same package can change upCard, currentPlayer, or direction directly. Selective visibility would make analysis and testing easier. 
