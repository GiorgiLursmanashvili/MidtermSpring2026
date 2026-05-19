** Refactoring Report **

*Intro - Incremental commit comments*
- Compiled and tested the code. All tests passed. 
- Analyzed existing functions. Defined the current configuration through characterization tests. Covered several edge cases. 
- I think I found a bug that makes the bot play a wildcard over a valid "skip". Leaving it as is for now. 
- Extracted several code blocks into meaningful functions. 
- Swapped isLegal() repeating definitions with a function call.
- I keep forgetting to add report changes as separate commits, sorry.
- At this point I have tried to extract card effects as separate classes. That way adding a new card would be much easier. Also card effect definitions do not belong in the gameplay loop. However for that I had to either pass it game state variables and handle their changes or make them call Main class itself for the static gamestate variables. None of the options seemed right so I figured it was time to export gameState itself out of Main into a separate class. This also achieved the "Model" portion of Model-View-Controller design pattern. 
- Also I keep running the tests before every commit. Everything is working properly. 
- Since I had the gamestate singled out already I extracted the view and controller logic out of the Main function as well.  In Gameview I put everything that interacts with the player/spectator. The rest of the logic ended up in the controller. The controller sets the player up and runs the main game loop. It is also responsible or bot behavior. 
- Fixed vague variable definitions. Replaced them with meaningful names. Should have probably done this first.
- Player variables were too spread out. Consolidated all player data into a single players list containing player class objects.  
- Code smells resolved so far: 
	Main class is disassembled
	Game loop code looks shorter because tasks are delegated to other functions. The loop is still the same though because we are not allowed to change behavior. The game is what it is. 
	CLI is fully contained in the View class. It is separated from game logic
	Duplicate legality checks are removed. 
	Cards are abstracted and standardized a bit but they're still primitive-heavy. Will work on that. 
	Parsing is no longer mixed with validation 
	scoring is no longer mixed with game completion. (fixed in the batch commit)
	Bot decisions are no longer mixed with rule definitions. (Still, isLegal is checked any time a bot plays. Maybe I should extract bot decisions out of controller and into a bot class.  I guessed the penalty card portion of the code was a safety net because neither the bots nor the player ever reach it so I left isLegal checks with bot deisions for now.)
- Cards were too primitive heavy and overall too split apart. Implementation was split between Effectfor(), string checks, and cardUtils utility functions. I moved their representation into the Card class. All checks still successful. 
- In Gamecontroller bot didn't check legality of Wild because it is always legal. Changed it so bot strategy and game rules are separated.
- Removed redundant scanner
- Shortened the game loop by separating out blocks with single coherent functions into separate methods.
- Resolved code smells other than previously shown:
	State was already separated out. Should have mentioned it before.
	Game loop even shorter.
	Don't think there is any hidden randomness. Seed is selected. The player makes choices. No other randomness.
	Player is clearly separated out. 
	Employed Enums to get rid of primitive comparisons. 
	Used abstract methods in Card to replace primitive switch statements.
This should conclude the refactoring work. 


** Refactoring Report as requested: **

* What behavior did you characterize before refactoring? *
Before refactoring I characterized the main game behaviors. Checks included:
 - How are the currently existing cards read?
 - How does isLegal behave?
 - How does the bot choose a card?
 - How do the turns change?
 - How are points calculated?
 - How are numbers calculated? 
 
 
 * What were the worst design problems you found? *
The worst design problems encountered were mutable global state and the fact that everything was global in general. There was zero separation of concerns. Game rules was mixed with bot decisions mixed with game state. Cards had no visible abstraction, being represented by primitive case and if checks littering the main function. The project clearly needed structure and that's what I provided.

* Which refactorings did you perform? *
Refactorings performed:
	Extracted repeating/multitasking code blocks into separate functions. (Split phase, Extract Method)
	Moved behaviorally related functions to separate classes.   (Move Method)
	Renamed vague variables, but surprisingly not a lot. 
	Created objects like Card and Player to encapsulate these concepts (Parameter Object Introduction).
	Used enums to eliminate conditional checks. 

* What behavior did you intentionally preserve? *
As instructed the game rule where the player who plays an illegal card draws a penatly card is preserved. With this behavior reprompting the player after the selection of a wrong card is also preserved. By design a penalty card will never be given out but since that was the original implementation so it shall remain. 

* What risks remain? *
I do not see many risks with this code. One probable risk is the penalty safety net. It is never used and isn't tested for. If the game evolves without updating this penalty it may show a false positive and fire when it should not. 
