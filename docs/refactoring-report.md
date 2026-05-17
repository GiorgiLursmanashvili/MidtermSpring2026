** Refactoring Report **

- Compiled and tested the code. All tests passed. 
- Analyzed existing functions. Defined the current configuration through characterization tests. Covered several edge cases. 
- I think I found a bug that makes the bot play a wildcard over a valid "skip". Leaving it as is for now. 
- Extracted several code blocks into meaningful functions. 
- Swapped isLegal() repeating definitions with a function call.
- I keep forgetting to add report changes as separate commits, sorry.
- At this point I have tried to extract card effects as separate classes. That way adding a new card would be much easier. Also card effect definitions do not belong in the gameplay loop. Hoever for that I had to either pass it game state variables and handle their changes or make them call Main class itself for the static gamestate variables. None of the options seemed right so I figured it was time to export gameState itself out of Main into a separate class. This also achieved the "Model" portion of Model-View-Controller design pattern. 
- Also I keep running the tests before every commit. Everything is working properly. 