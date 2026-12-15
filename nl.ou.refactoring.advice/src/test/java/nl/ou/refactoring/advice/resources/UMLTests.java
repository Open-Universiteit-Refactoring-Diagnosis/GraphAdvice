package nl.ou.refactoring.advice.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDanger;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerDoubleDefinition;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerMissingDefinition;

final class UMLTests {
	@ParameterizedTest
	@DisplayName("Should return the appropriate message template for a danger note in a UML Class Diagram")
	@MethodSource("getDangerNoteMessageTemplateTestArguments")
	public void getDangerNoteMessageTemplateTests(
			final GraphNodeDanger dangerNode,
			final Locale locale,
			final String expected) {
		Locale.setDefault(locale);
		final var actual = ResourceProvider.UML.getDangerNoteMessageTemplate(dangerNode.getClass());
		assertEquals(expected, actual);
	}

	public static Stream<Arguments> getDangerNoteMessageTemplateTestArguments() {
		final var argumentsList = new ArrayList<Arguments>();

		final var graphDoubleDefinition = new Graph("Double Definition");
		final var doubleDefinitionNode = new GraphNodeDangerDoubleDefinition(graphDoubleDefinition);
		argumentsList
				.add(Arguments.of(doubleDefinitionNode, Locale.forLanguageTag("en-US"), "Double Definition on '{0}'"));
		argumentsList
				.add(Arguments.of(doubleDefinitionNode, Locale.forLanguageTag("nl-NL"), "Dubbele Definitie op '{0}'"));

		final var graphMissingDefinition = new Graph("Missing Definition");
		final var missingDefinitionNode = new GraphNodeDangerMissingDefinition(graphMissingDefinition);
		argumentsList.add(
				Arguments.of(missingDefinitionNode, Locale.forLanguageTag("en-US"), "Missing Definition on '{0}'"));
		argumentsList.add(
				Arguments.of(missingDefinitionNode, Locale.forLanguageTag("nl-NL"), "Ontbrekende Definitie op '{0}'"));

		return argumentsList.stream();
	}
}
