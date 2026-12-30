package nl.ou.refactoring.advice.uml.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCodeAccessModifier;
import nl.ou.refactoring.advice.nodes.code.GraphNodePackage;
import nl.ou.refactoring.advice.nodes.code.GraphNodeType;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeAttribute;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperationParameter;
import nl.ou.refactoring.advice.nodes.code.tokens.GraphNodeIdentifier;
import nl.ou.refactoring.advice.nodes.diagnosisresolutions.dangers.GraphNodeDangerDoubleDefinition;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddField;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddMethod;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveField;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;

final class UMLClassDiagramTests {
	public static Stream<Arguments> fromGraphTestArguments() {
		return Stream.of(
				getGraphRenameAttributeDoubleDefinitionBeforeRefactoringTest(),
				getGraphRenameAttributeDoubleDefinitionAfterRefactoringTest(),
				getGraphRenameOperationDoubleDefinitionBeforeRefactoringTest(),
				getGraphRenameOperationDoubleDefinitionAfterRefactoringTest());
	}

	private static Graph getGraphRenameAttributeDoubleDefinition() {
		final var graph = new Graph("Move Attribute causes Double Definition");

		// Code Context
		final var typeNodeString = new GraphNodeType(graph, "String");
		final var packageNodeTest = new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "test"));
		final var classNodeTest = new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "TestClass"));
		packageNodeTest.has(classNodeTest);
		final var attributeNodeTest =
				new GraphNodeAttribute(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "testAttribute"),
						GraphNodeCodeAccessModifier.PUBLIC);
		attributeNodeTest.is(typeNodeString);
		classNodeTest.has(attributeNodeTest);
		final var attributeNodeDouble =
				new GraphNodeAttribute(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "testAttributeDouble"),
						GraphNodeCodeAccessModifier.PUBLIC);
		attributeNodeTest.is(typeNodeString);
		classNodeTest.has(attributeNodeDouble);
		final var operationNodeTestParameter1 =
				new GraphNodeOperationParameter(graph, GraphNodeIdentifier.computeIdentifier(graph, "testParameter"));
		operationNodeTestParameter1.is(typeNodeString);
		final var operationNodeTestParameters = List.of(operationNodeTestParameter1);
		final var operationNodeTest =
				new GraphNodeOperation(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "testOperation"),
						operationNodeTestParameters,
						GraphNodeCodeAccessModifier.PUBLIC);
		operationNodeTest.hasReturnType(typeNodeString);
		classNodeTest.has(operationNodeTest);

		// Mechanics
		final var start = graph.start();
		final var addAttributeMicrostepNode = new GraphNodeMicrostepAddField(graph);
		start.precedes(addAttributeMicrostepNode);
		final var attributeNodeTestRenamed =
				new GraphNodeAttribute(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "testAttributeDouble"),
						GraphNodeCodeAccessModifier.PUBLIC);
		classNodeTest.has(attributeNodeTestRenamed);
		addAttributeMicrostepNode.adds(attributeNodeTestRenamed);
		final var removeAttributeMicrostepNode = new GraphNodeMicrostepRemoveField(graph);
		removeAttributeMicrostepNode.removes(attributeNodeTest);
		addAttributeMicrostepNode.precedes(removeAttributeMicrostepNode);
		removeAttributeMicrostepNode.finalises();

		// Diagnosis and Resolutions
		final var doubleDefinitionDangerNode = new GraphNodeDangerDoubleDefinition(graph);
		addAttributeMicrostepNode.causes(doubleDefinitionDangerNode);
		doubleDefinitionDangerNode.affects(attributeNodeTestRenamed);

		return graph;
	}

	private static Arguments getGraphRenameAttributeDoubleDefinitionAfterRefactoringTest() {
		final var graph = getGraphRenameAttributeDoubleDefinition();

		final var diagramName = "Double Definition (After)";
		final var diagramType = UMLClassDiagram.DiagramType.AFTER_REFACTORING;

		final Consumer<UMLClassDiagram> validator = (diagram) -> {
			assertEquals(diagramName, diagram.getDiagramName());
			final var umlPackages = diagram.getPackages();
			assertEquals(1, umlPackages.size());
			final var umlPackage = umlPackages.stream().findAny().get();
			final var umlClasses = umlPackage.getClasses();
			assertEquals(1, umlClasses.size());
			final var umlClass = umlClasses.stream().findAny().get();
			final var umlClassOperations = umlClass.getOperations();
			assertEquals(1, umlClassOperations.size());
			final var umlClassAttributes = umlClass.getAttributes();
			assertEquals(2, umlClassAttributes.size());
			final var umlNotes = diagram.getNotes();
			assertEquals(1, umlNotes.size());
		};

		return Arguments.of(graph, diagramName, diagramType, validator);
	}

	private static Arguments getGraphRenameAttributeDoubleDefinitionBeforeRefactoringTest() {
		final var graph = getGraphRenameAttributeDoubleDefinition();

		final var diagramName = "Double Definition (before)";
		final var diagramType = UMLClassDiagram.DiagramType.BEFORE_REFACTORING;

		final Consumer<UMLClassDiagram> validator = (diagram) -> {
			assertEquals(diagramName, diagram.getDiagramName());
			final var umlPackages = diagram.getPackages();
			assertEquals(1, umlPackages.size());
			final var umlPackage = umlPackages.stream().findAny().get();
			final var umlClasses = umlPackage.getClasses();
			assertEquals(1, umlClasses.size());
			final var umlClass = umlClasses.stream().findAny().get();
			final var umlClassOperations = umlClass.getOperations();
			assertEquals(1, umlClassOperations.size());
			final var umlClassAttributes = umlClass.getAttributes();
			assertEquals(2, umlClassAttributes.size());
			final var umlNotes = diagram.getNotes();
			assertEquals(0, umlNotes.size());
		};

		return Arguments.of(graph, diagramName, diagramType, validator);
	}

	private static Graph getGraphRenameOperationDoubleDefinition() {
		final var graph = new Graph("Move Attribute causes Double Definition");

		// Code Context
		final var typeNodeString = new GraphNodeType(graph, "String");
		final var packageNodeTest = new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "test"));
		final var classNodeTest = new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "TestClass"));
		packageNodeTest.has(classNodeTest);
		final var attributeNodeTest =
				new GraphNodeAttribute(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "testAttribute"),
						GraphNodeCodeAccessModifier.PUBLIC);
		attributeNodeTest.is(typeNodeString);
		classNodeTest.has(attributeNodeTest);
		final var operationNodeTestParameter1 =
				new GraphNodeOperationParameter(graph, GraphNodeIdentifier.computeIdentifier(graph, "testParameter"));
		operationNodeTestParameter1.is(typeNodeString);
		final var operationNodeTestParameters = List.of(operationNodeTestParameter1);
		final var operationNodeTest =
				new GraphNodeOperation(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "testOperation"),
						operationNodeTestParameters,
						GraphNodeCodeAccessModifier.PUBLIC);
		operationNodeTest.hasReturnType(typeNodeString);
		classNodeTest.has(operationNodeTest);
		final var operationNodeDoubleParameter1 =
				new GraphNodeOperationParameter(graph, GraphNodeIdentifier.computeIdentifier(graph, "testParameter"));
		operationNodeDoubleParameter1.is(typeNodeString);
		final var operationNodeDoubleParameters = new ArrayList<GraphNodeOperationParameter>();
		final var operationNodeDouble =
				new GraphNodeOperation(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "testOperationDouble"),
						operationNodeDoubleParameters,
						GraphNodeCodeAccessModifier.PUBLIC);
		operationNodeDouble.hasReturnType(typeNodeString);
		classNodeTest.has(operationNodeDouble);

		// Mechanics
		final var start = graph.start();
		final var addOperationMicrostepNode = new GraphNodeMicrostepAddMethod(graph);
		start.precedes(addOperationMicrostepNode);
		final var operationNodeTestRenamed =
				new GraphNodeOperation(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "testOperationDouble"),
						GraphNodeCodeAccessModifier.PUBLIC);
		classNodeTest.has(operationNodeTestRenamed);
		addOperationMicrostepNode.adds(operationNodeTestRenamed);
		final var removeOperationMicrostepNode = new GraphNodeMicrostepRemoveMethod(graph);
		removeOperationMicrostepNode.removes(operationNodeTest);
		addOperationMicrostepNode.precedes(removeOperationMicrostepNode);
		removeOperationMicrostepNode.finalises();

		// Diagnosis and Resolutions
		final var doubleDefinitionDangerNode = new GraphNodeDangerDoubleDefinition(graph);
		addOperationMicrostepNode.causes(doubleDefinitionDangerNode);
		doubleDefinitionDangerNode.affects(operationNodeTestRenamed);

		return graph;
	}

	private static Arguments getGraphRenameOperationDoubleDefinitionAfterRefactoringTest() {
		final var graph = getGraphRenameOperationDoubleDefinition();

		final var diagramName = "Double Definition (After)";
		final var diagramType = UMLClassDiagram.DiagramType.AFTER_REFACTORING;

		final Consumer<UMLClassDiagram> validator = (diagram) -> {
			assertEquals(diagramName, diagram.getDiagramName());
			final var umlPackages = diagram.getPackages();
			assertEquals(1, umlPackages.size());
			final var umlPackage = umlPackages.stream().findAny().get();
			final var umlClasses = umlPackage.getClasses();
			assertEquals(1, umlClasses.size());
			final var umlClass = umlClasses.stream().findAny().get();
			final var umlClassAttributes = umlClass.getAttributes();
			assertEquals(1, umlClassAttributes.size());
			final var umlClassOperations = umlClass.getOperations();
			assertEquals(2, umlClassOperations.size());
			final var umlNotes = diagram.getNotes();
			assertEquals(1, umlNotes.size());
		};

		return Arguments.of(graph, diagramName, diagramType, validator);
	}

	private static Arguments getGraphRenameOperationDoubleDefinitionBeforeRefactoringTest() {
		final var graph = getGraphRenameOperationDoubleDefinition();

		final var diagramName = "Double Definition (Double)";
		final var diagramType = UMLClassDiagram.DiagramType.BEFORE_REFACTORING;

		final Consumer<UMLClassDiagram> validator = (diagram) -> {
			assertEquals(diagramName, diagram.getDiagramName());
			final var umlPackages = diagram.getPackages();
			assertEquals(1, umlPackages.size());
			final var umlPackage = umlPackages.stream().findAny().get();
			final var umlClasses = umlPackage.getClasses();
			assertEquals(1, umlClasses.size());
			final var umlClass = umlClasses.stream().findAny().get();
			final var umlClassAttributes = umlClass.getAttributes();
			assertEquals(1, umlClassAttributes.size());
			final var umlClassOperations = umlClass.getOperations();
			assertEquals(2, umlClassOperations.size());
			final var umlNotes = diagram.getNotes();
			assertEquals(0, umlNotes.size());
		};

		return Arguments.of(graph, diagramName, diagramType, validator);
	}

	@DisplayName("Should translate a UML Class Diagram from a Refactoring Advice Graph")
	@ParameterizedTest
	@MethodSource("fromGraphTestArguments")
	public void fromGraphTests(
			Graph graph,
			String diagramName,
			UMLClassDiagram.DiagramType diagramType,
			Consumer<UMLClassDiagram> validator) {
		final var umlClassDiagram = UMLClassDiagram.fromGraph(graph, diagramName, diagramType);
		validator.accept(umlClassDiagram);
	}
}
