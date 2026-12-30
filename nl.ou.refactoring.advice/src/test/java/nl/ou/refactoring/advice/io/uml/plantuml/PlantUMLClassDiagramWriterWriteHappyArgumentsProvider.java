package nl.ou.refactoring.advice.io.uml.plantuml;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.support.ParameterDeclarations;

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
import nl.ou.refactoring.advice.uml.structure.UMLClassDiagram;
import nl.ou.refactoring.advice.uml.structure.UMLClassDiagram.DiagramType;

final class PlantUMLClassDiagramWriterWriteHappyArgumentsProvider implements ArgumentsProvider {
	private static String getPlantUMLSample(String name) throws IOException {
		final var classLoader = PlantUMLClassDiagramWriterWriteHappyArgumentsProvider.class.getClassLoader();
		final var inputStream = classLoader.getResourceAsStream(name);
		if (inputStream == null) {
			throw new IllegalArgumentException("File not found");
		}
		try (final var streamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
				final var reader = new BufferedReader(streamReader)) {
			return reader.lines().collect(Collectors.joining("\r\n"));
		} catch (IOException e) {
			throw e;
		}
	}

	private static Arguments simplePackageSimpleClassAfter() throws IOException {
		final var graph = simplePackageSimpleClassGraph();

		final var umlClassDiagram =
				UMLClassDiagram.fromGraph(graph, "Simple Package Simple Class (AFTER)", DiagramType.AFTER_REFACTORING);

		try {
			final var expectedResult = getPlantUMLSample("plantuml/SimplePackageSimpleClass_After.puml");
			return Arguments.of(umlClassDiagram, expectedResult);
		} catch (IOException e) {
			e.printStackTrace();
			throw e;
		}
	}

	private static Arguments simplePackageSimpleClassBefore() throws IOException {
		final var graph = simplePackageSimpleClassGraph();

		final var umlClassDiagram =
				UMLClassDiagram
						.fromGraph(graph, "Simple Package Simple Class (BEFORE)", DiagramType.BEFORE_REFACTORING);

		try {
			final var expectedResult = getPlantUMLSample("plantuml/SimplePackageSimpleClass_Before.puml");
			return Arguments.of(umlClassDiagram, expectedResult);
		} catch (IOException e) {
			e.printStackTrace();
			throw e;
		}
	}

	private static Graph simplePackageSimpleClassGraph() {
		final var graph = new Graph("Simple Package Simple Class");

		// Code Context
		final var typeNodeString = new GraphNodeType(graph, "String");
		final var packageNode =
				new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "simplePackage"));
		final var classNode = new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "simpleClass"));
		packageNode.has(classNode);
		final var attributeNode =
				new GraphNodeAttribute(graph, GraphNodeIdentifier.computeIdentifier(graph, "simpleAttribute"));
		attributeNode.is(typeNodeString);
		final var attributeNodeSecond =
				new GraphNodeAttribute(graph, GraphNodeIdentifier.computeIdentifier(graph, "simpleAttributeRenamed"));
		attributeNodeSecond.is(typeNodeString);
		final var operationNode =
				new GraphNodeOperation(graph, GraphNodeIdentifier.computeIdentifier(graph, "simpleOperation"));
		operationNode.hasReturnType(typeNodeString);
		classNode.has(attributeNode);
		classNode.has(attributeNodeSecond);
		classNode.has(operationNode);

		// Mechanics
		final var startNode = graph.start();
		final var addFieldMicrostepNode = new GraphNodeMicrostepAddField(graph);
		startNode.precedes(addFieldMicrostepNode);
		addFieldMicrostepNode.adds(attributeNodeSecond);
		final var removeFieldMicrostepNode = new GraphNodeMicrostepRemoveField(graph);
		addFieldMicrostepNode.precedes(removeFieldMicrostepNode);
		removeFieldMicrostepNode.removes(attributeNode);
		removeFieldMicrostepNode.finalises();

		return graph;
	}

	private static Arguments simplePackageSimpleClassWithDoubleDefinitionDangerAfter() throws IOException {
		final var graph = simplePackageSimpleClassWithDoubleDefinitionDangerGraph();

		final var umlClassDiagram =
				UMLClassDiagram.fromGraph(graph, "Simple Package Simple Class (AFTER)", DiagramType.AFTER_REFACTORING);

		try {
			final var expectedResult =
					getPlantUMLSample("plantuml/SimplePackageSimpleClassWithDoubleDefinitionDanger_After.puml");
			return Arguments.of(umlClassDiagram, expectedResult);
		} catch (IOException e) {
			e.printStackTrace();
			throw e;
		}
	}

	private static Arguments simplePackageSimpleClassWithDoubleDefinitionDangerBefore() throws IOException {
		final var graph = simplePackageSimpleClassWithDoubleDefinitionDangerGraph();

		final var umlClassDiagram =
				UMLClassDiagram
						.fromGraph(graph, "Simple Package Simple Class (BEFORE)", DiagramType.BEFORE_REFACTORING);

		try {
			final var expectedResult =
					getPlantUMLSample("plantuml/SimplePackageSimpleClassWithDoubleDefinitionDanger_Before.puml");
			return Arguments.of(umlClassDiagram, expectedResult);
		} catch (IOException e) {
			e.printStackTrace();
			throw e;
		}
	}

	private static Graph simplePackageSimpleClassWithDoubleDefinitionDangerGraph() {
		final var graph = simplePackageSimpleClassGraph();

		// Diagnosis and Resolutions
		final var doubleDefinitionDangerNode = new GraphNodeDangerDoubleDefinition(graph);
		final var attributeNodeRenamed =
				graph.getNodes(GraphNodeAttribute.class)
						.stream()
						.filter((operationNode) -> operationNode.getAttributeName().equals("simpleAttributeRenamed"))
						.findAny()
						.get();
		doubleDefinitionDangerNode.affects(attributeNodeRenamed);
		final var addFieldMicrostepNode = graph.getNodes(GraphNodeMicrostepAddField.class).stream().findAny().get();
		addFieldMicrostepNode.causes(doubleDefinitionDangerNode);

		return graph;
	}

	private static Arguments stackedPackagesSimpleClassAfter() throws IOException {
		final var graph = stackedPackagesSimpleClassGraph();

		final var umlClassDiagram =
				UMLClassDiagram
						.fromGraph(graph, "Stacked Packages Simple Class (AFTER)", DiagramType.AFTER_REFACTORING);

		try {
			final var expectedResult = getPlantUMLSample("plantuml/StackedPackagesSimpleClass_After.puml");
			return Arguments.of(umlClassDiagram, expectedResult);
		} catch (IOException e) {
			e.printStackTrace();
			throw e;
		}
	}

	private static Arguments stackedPackagesSimpleClassBefore() throws IOException {
		final var graph = stackedPackagesSimpleClassGraph();

		final var umlClassDiagram =
				UMLClassDiagram
						.fromGraph(graph, "Stacked Packages Simple Class (BEFORE)", DiagramType.BEFORE_REFACTORING);

		try {
			final var expectedResult = getPlantUMLSample("plantuml/StackedPackagesSimpleClass_Before.puml");
			return Arguments.of(umlClassDiagram, expectedResult);
		} catch (IOException e) {
			e.printStackTrace();
			throw e;
		}
	}

	private static Graph stackedPackagesSimpleClassGraph() {
		final var graph = new Graph("Stacked Packages Simple Class");

		// Code Context
		final var typeNodeString = new GraphNodeType(graph, "String");
		final var packageNodeParent =
				new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "parentPackage"));
		final var packageNodeChild =
				new GraphNodePackage(graph, GraphNodeIdentifier.computeIdentifier(graph, "childPackage"));
		packageNodeParent.has(packageNodeChild);
		final var classNode = new GraphNodeClass(graph, GraphNodeIdentifier.computeIdentifier(graph, "simpleClass"));
		packageNodeChild.has(classNode);
		final var attributeNode =
				new GraphNodeAttribute(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "simpleAttribute"),
						GraphNodeCodeAccessModifier.PUBLIC);
		attributeNode.is(typeNodeString);
		final var operationNodeParameter1 =
				new GraphNodeOperationParameter(graph, GraphNodeIdentifier.computeIdentifier(graph, "parameter1"));
		operationNodeParameter1.is(typeNodeString);
		final var operationNodeParameters = List.of(operationNodeParameter1);
		final var operationNode =
				new GraphNodeOperation(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "operationWithParameters"),
						operationNodeParameters,
						GraphNodeCodeAccessModifier.PUBLIC);
		operationNode.hasReturnType(typeNodeString);
		final var operationNodeRenamedParameter1 =
				new GraphNodeOperationParameter(graph, GraphNodeIdentifier.computeIdentifier(graph, "parameter1"));
		operationNodeRenamedParameter1.is(typeNodeString);
		final var operationNodeRenamedParameters = List.of(operationNodeRenamedParameter1);
		final var operationNodeRenamed =
				new GraphNodeOperation(
						graph,
						GraphNodeIdentifier.computeIdentifier(graph, "operationWithParametersRenamed"),
						operationNodeRenamedParameters,
						GraphNodeCodeAccessModifier.PUBLIC);
		operationNodeRenamed.hasReturnType(typeNodeString);
		classNode.has(attributeNode);
		classNode.has(operationNode);
		classNode.has(operationNodeRenamed);

		// Mechanics
		final var startNode = graph.start();
		final var addMethodMicrostepNode = new GraphNodeMicrostepAddMethod(graph);
		startNode.precedes(addMethodMicrostepNode);
		addMethodMicrostepNode.adds(operationNodeRenamed);
		final var removeMethodMicrostepNode = new GraphNodeMicrostepRemoveMethod(graph);
		addMethodMicrostepNode.precedes(removeMethodMicrostepNode);
		removeMethodMicrostepNode.removes(operationNode);
		removeMethodMicrostepNode.finalises();

		return graph;
	}

	@Override
	public Stream<? extends Arguments> provideArguments(ParameterDeclarations parameters, ExtensionContext context)
			throws Exception {
		return Stream.of(
				simplePackageSimpleClassBefore(),
				simplePackageSimpleClassAfter(),
				stackedPackagesSimpleClassBefore(),
				stackedPackagesSimpleClassAfter(),
				simplePackageSimpleClassWithDoubleDefinitionDangerBefore(),
				simplePackageSimpleClassWithDoubleDefinitionDangerAfter());
	}
}
