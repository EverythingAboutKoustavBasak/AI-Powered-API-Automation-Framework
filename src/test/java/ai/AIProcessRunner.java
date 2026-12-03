package ai;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class AIProcessRunner {
	
	
	
	/*
	 * Java Executes Python
	 * 
	 * Executes the Python AI application
	 * 
	 * Responsibility: Execute your Python application from Java.
	 * 
	 * After Java creates input.json, it needs to trigger the Python application.
	 * 
	 * 
	 * What happens here?
		1. Java starts the Python interpreter.
		2. Python executes runner.py.
		3. Python reads input.json.
		4. Python analyzes the failure using Gemini/OpenAI/claude.
		5. Python generates output.json.
		6. Python process finishes and returns an exit code.
	 * 
	 * 
	 * Java → Starts Python → Python performs AI analysis.
	 * 
	 */

    public static void runPythonAI() {
        try {

        	//ProcessBuilder is a Java class used to create and manage external operating-system processes.
            ProcessBuilder pb = new ProcessBuilder("ai/.venv/Scripts/python.exe", "ai/runner.py"); //ProcessBuilder configures the process.

            pb.redirectErrorStream(true); //This makes it easier to capture both Python logs and errors using one BufferedReader

            //start() launches the process. Process represents the running process and provides methods to interact with it.
            Process process = pb.start(); //This actually starts the external Python process.

            /*
             * process.getInputStream() - Gets the output stream from the Python process.
             * 
             * new InputStreamReader(...) - Converts the byte stream into a character stream.
             * 
             * new BufferedReader(...) - Allows you to read the output line by line.
             * 
             * while ((line = reader.readLine()) != null) - Keeps reading until Python finishes producing output and closes its output stream.
             * 
             * 
             * 
             */
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    System.out.println("[AI] " + line);
                }
            }

            
            /*
             * 
             * waitFor() makes the Java thread wait until the Python process finishes.
             * 0 = Process completed successfully
             * non - zero = Process indicates failure
             * 
             */
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new RuntimeException(
                        "Python AI process failed with exit code: " + exitCode);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error running in Python AI", e);
        }
    }
}
