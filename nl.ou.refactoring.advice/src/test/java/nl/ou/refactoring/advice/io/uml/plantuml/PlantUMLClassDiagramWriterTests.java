package nl.ou.refactoring.advice.io.uml.plantuml;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.StringWriter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;

import nl.ou.refactoring.advice.uml.structure.UMLClassDiagram;

final class PlantUMLClassDiagramWriterTests {
	@ParameterizedTest
	@ArgumentsSource(PlantUMLClassDiagramWriterWriteHappyArgumentsProvider.class)
	@DisplayName("Should write PlantUML from UML Class Diagram")
	public void writeTests(UMLClassDiagram umlClassDiagram, String expectedResult) {
		final var plantUMLStringWriter = new StringWriter();
		final var plantUMLClassDiagramWriter = new PlantUMLClassDiagramWriter(plantUMLStringWriter);
		plantUMLClassDiagramWriter.write(umlClassDiagram);
		plantUMLClassDiagramWriter.close();
		final var actualResult = plantUMLStringWriter.toString();
		assertEquals(expectedResult, actualResult);
	}
}
