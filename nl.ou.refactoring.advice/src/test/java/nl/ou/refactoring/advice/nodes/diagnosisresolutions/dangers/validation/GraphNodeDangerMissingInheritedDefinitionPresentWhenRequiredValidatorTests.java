package nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.nodes.code.GraphNodePackage;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;
import nl.ou.refactoring.advice.nodes.code.tokens.GraphNodeIdentifier;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerMissingInheritedDefinition;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddMethod;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;
import nl.ou.refactoring.advice.validation.GraphValidationEngine;

final class GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidatorTests {
	private static Graph createGraphDangerMissingInheritedDefinitionMissing() {
		final var graph = new Graph("Graph missing Missing Inherited Definition");
		final var graphStart = graph.start();
		final var addMethodNode = new GraphNodeMicrostepAddMethod(graph);
		graphStart.precedes(addMethodNode);
		final var removeMethodNode = new GraphNodeMicrostepRemoveMethod(graph);
		addMethodNode.precedes(removeMethodNode);
		removeMethodNode.relatesTo(addMethodNode);
		removeMethodNode.finalises();

		final var packageNode = new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "test"));
		final var classSourceNode =
				new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "ClassSuper"));
		final var operationSourceNode =
				new GraphNodeOperation(graph, GraphNodeIdentifier.computeIdentifier(graph, "foo"));
		final var classDestinationNode =
				new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "ClassSpecialisation1"));
		final var operationDestinationNode =
				new GraphNodeOperation(graph, GraphNodeIdentifier.computeIdentifier(graph, "foo"));
		final var classSiblingNode =
				new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "ClassSpecialisation2"));
		packageNode.has(classSourceNode);
		classSourceNode.has(operationSourceNode);
		packageNode.has(classDestinationNode);
		classDestinationNode.is(classSourceNode);
		classDestinationNode.has(operationDestinationNode);
		addMethodNode.adds(operationDestinationNode);
		removeMethodNode.removes(operationSourceNode);
		classSiblingNode.is(classSourceNode);

		return graph;
	}

	private static Graph createGraphDangerMissingInheritedDefinitionNotRequired() {
		final var graph = new Graph("Graph missing Missing Inherited Definition");
		final var graphStart = graph.start();
		final var addMethodNode = new GraphNodeMicrostepAddMethod(graph);
		graphStart.precedes(addMethodNode);
		final var removeMethodNode = new GraphNodeMicrostepRemoveMethod(graph);
		addMethodNode.precedes(removeMethodNode);
		removeMethodNode.relatesTo(addMethodNode);
		removeMethodNode.finalises();

		final var packageNode = new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "test"));
		final var classSourceNode =
				new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "ClassSuper"));
		final var operationSourceNode =
				new GraphNodeOperation(graph, GraphNodeIdentifier.computeIdentifier(graph, "foo"));
		final var classDestinationNode =
				new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "ClassSpecialisation"));
		final var operationDestinationNode =
				new GraphNodeOperation(graph, GraphNodeIdentifier.computeIdentifier(graph, "foo"));
		packageNode.has(classSourceNode);
		classSourceNode.has(operationSourceNode);
		packageNode.has(classDestinationNode);
		classDestinationNode.is(classSourceNode);
		classDestinationNode.has(operationDestinationNode);
		addMethodNode.adds(operationDestinationNode);
		removeMethodNode.removes(operationSourceNode);

		return graph;
	}

	private static Graph createGraphDangerMissingInheritedDefinitionPresent() {
		final var graph = new Graph("Graph missing Missing Inherited Definition");
		final var graphStart = graph.start();
		final var addMethodNode = new GraphNodeMicrostepAddMethod(graph);
		graphStart.precedes(addMethodNode);
		final var removeMethodNode = new GraphNodeMicrostepRemoveMethod(graph);
		addMethodNode.precedes(removeMethodNode);
		removeMethodNode.relatesTo(addMethodNode);
		removeMethodNode.finalises();

		final var packageNode = new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "test"));
		final var classSourceNode =
				new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "ClassSuper"));
		final var operationSourceNode =
				new GraphNodeOperation(graph, GraphNodeIdentifier.computeIdentifier(graph, "foo"));
		final var classDestinationNode =
				new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "ClassSpecialisation"));
		final var operationDestinationNode =
				new GraphNodeOperation(graph, GraphNodeIdentifier.computeIdentifier(graph, "foo"));
		packageNode.has(classSourceNode);
		classSourceNode.has(operationSourceNode);
		packageNode.has(classDestinationNode);
		classDestinationNode.is(classSourceNode);
		classDestinationNode.has(operationDestinationNode);
		addMethodNode.adds(operationDestinationNode);
		removeMethodNode.removes(operationSourceNode);

		final var dangerMissingInheritedDefinition = new GraphNodeDangerMissingInheritedDefinition(graph);
		removeMethodNode.causes(dangerMissingInheritedDefinition);
		dangerMissingInheritedDefinition.affects(operationSourceNode);
		dangerMissingInheritedDefinition.affects(classDestinationNode);

		return graph;
	}

	public static Stream<Arguments> fixTestParameters() {
		return Stream.of(Arguments.of(createGraphDangerMissingInheritedDefinitionMissing()));
	}

	public static Stream<Arguments> validateTestParameters() {
		return Stream.of(
				Arguments.of(createGraphDangerMissingInheritedDefinitionMissing(), false),
				Arguments.of(createGraphDangerMissingInheritedDefinitionNotRequired(), true),
				Arguments.of(createGraphDangerMissingInheritedDefinitionPresent(), true));
	}

	@DisplayName("Graph Missing Inherited Definition present when required validation fix")
	@ParameterizedTest
	@MethodSource("fixTestParameters")
	public void fixTest(Graph graph) {
		final var engine = new GraphValidationEngine();
		engine.addValidator(GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidator.INSTANCE);
		final var results = engine.validate(graph);
		assertFalse(results.isEmpty());
		assertEquals(results.size(), 1);
		final var result = results.stream().findAny().get();
		assertInstanceOf(GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidationResult.class, result);

		// Validate danger is actually absent.
		assertTrue(graph.getNodes(GraphNodeDangerMissingInheritedDefinition.class).isEmpty());

		final var missingInheritedDefinitionValidationResult =
				(GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidationResult) result;
		missingInheritedDefinitionValidationResult.fix(false);

		// Validate danger is not absent anymore.
		final var dangers = graph.getNodes(GraphNodeDangerMissingInheritedDefinition.class);
		assertFalse(dangers.isEmpty());
	}

	@DisplayName("Graph Missing Inherited Definition when required validation")
	@ParameterizedTest
	@MethodSource("validateTestParameters")
	public void validateTest(Graph graph, boolean isValidExpected) {
		final var engine = new GraphValidationEngine();
		engine.addValidator(GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidator.INSTANCE);
		final var results = engine.validate(graph);
		assertFalse(results.isEmpty());
		assertEquals(results.size(), 1);
		final var result = results.stream().findAny().get();
		assertInstanceOf(GraphNodeDangerMissingInheritedDefinitionPresentWhenRequiredValidationResult.class, result);
		assertEquals(isValidExpected, result.getIsValid());
	}
}
