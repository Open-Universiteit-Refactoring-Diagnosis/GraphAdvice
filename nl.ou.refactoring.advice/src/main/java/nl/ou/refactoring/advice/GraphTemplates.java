package nl.ou.refactoring.advice;

import java.io.StringReader;
import java.util.Scanner;

import nl.ou.refactoring.advice.io.GraphReaderException;
import nl.ou.refactoring.advice.io.json.GraphJsonReader;

/**
 * Accesses JSON resource files that contain default Refactoring Advice Graphs.
 */
public final class GraphTemplates {
	private static String loadJson(String resourceName) {
		final var jsonResourceStream = GraphTemplates.class.getResourceAsStream(resourceName);
		final var jsonScanner = new Scanner(jsonResourceStream).useDelimiter("\\A");
		final var json = jsonScanner.hasNext() ? jsonScanner.next() : "";
		jsonScanner.close();
		return json;
	}

	/**
	 * A "Move Field" Refactoring Advice Graph.
	 * 
	 * @return The "Move Field" Refactoring Advice Graph as contained in the JSON
	 *         file.
	 * @throws GraphReaderException Thrown if reading and/or interpreting the JSON
	 *                              file failed.
	 */
	public static Graph moveField() throws GraphReaderException {
		return readGraph("/refactorings/MoveField.json");
	}

	/**
	 * A "Move Method" Refactoring Advice Graph.
	 * 
	 * @return The "Move Method" Refactoring Advice Graph as contained in the JSON
	 *         file.
	 * @throws GraphReaderException Thrown if reading and/or interpreting the JSON
	 *                              file failed.
	 */
	public static Graph moveMethod() throws GraphReaderException {
		return readGraph("/refactorings/MoveMethod.json");
	}

	/**
	 * A "Pull Up Method" Refactoring Advice Graph.
	 * 
	 * @return The "Pull Up Method" Refactoring Advice Graph as contained in the
	 *         JSON file.
	 * @throws GraphReaderException Thrown if reading and/or interpreting the JSON
	 *                              file failed.
	 */
	public static Graph pullUpMethod() throws GraphReaderException {
		return readGraph("/refactorings/PullUpMethod.json");
	}

	/**
	 * A "Push Down Method" Refactoring Advice Graph.
	 * 
	 * @return The "Push Down Method" Refactoring Advice Graph as contained in the
	 *         JSON file.
	 * @throws GraphReaderException Thrown if reading and/or interpreting the JSON
	 *                              file failed.
	 */
	public static Graph pushDownMethod() throws GraphReaderException {
		return readGraph("/refactorings/PushDownMethod.json");
	}

	private static Graph readGraph(String resourceName) throws GraphReaderException {
		final var renameMethodJson = loadJson(resourceName);
		final var stringReader = new StringReader(renameMethodJson);
		final var graphJsonReader = new GraphJsonReader(stringReader);
		return graphJsonReader.read();
	}

	/**
	 * A "Rename Field" Refactoring Advice Graph.
	 * 
	 * @return The "Rename Field" Refactoring Advice Graph as contained in the JSON
	 *         file.
	 * @throws GraphReaderException Thrown if reading and/or interpreting the JSON
	 *                              file failed.
	 */
	public static Graph renameField() throws GraphReaderException {
		return readGraph("/refactorings/RenameField.json");
	}

	/**
	 * A "Rename Method" Refactoring Advice Graph.
	 * 
	 * @return The "Rename Method" Refactoring Advice Graph as contained in the JSON
	 *         file.
	 * @throws GraphReaderException Thrown if reading and/or interpreting the JSON
	 *                              file failed.
	 */
	public static Graph renameMethod() throws GraphReaderException {
		return readGraph("/refactorings/RenameMethod.json");
	}

	private GraphTemplates() {
		// NOOP; this is a static class.
	}
}
