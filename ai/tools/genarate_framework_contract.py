#Instead of typing the contract by hand (as you did in framework_api.json), 
#this script reads your Java source files and builds the contract automatically.


#A hand-written contract goes out of date. If someone adds ApiClient.patch() or renames a parameter, 
#framework_api.json still shows the old version, and 
#the AI generates code against methods that no longer match. 
#Generating the contract from the code keeps the AI's view in sync with the real code.

#It reads commented-out code. Your ApiClient.java still has the old methods commented out, 
#like // public static Response patch(...). A regex doesn't understand comments, so the contract will list patch, 
#a method that doesn't exist. The AI would then use it, and the code wouldn't compile. 
#For get, post, put and delete, the real methods come later in the file and overwrite the commented ones, 
#so only patch is wrong.

#thats why i skip this layer right now - will add it in future