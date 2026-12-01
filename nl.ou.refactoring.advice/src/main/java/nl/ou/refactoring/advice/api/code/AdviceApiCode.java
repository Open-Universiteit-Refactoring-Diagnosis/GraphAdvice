package nl.ou.refactoring.advice.api.code;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.nio.file.Path;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.api.AdviceApiCodeClassSpecificationNotFoundException;
import nl.ou.refactoring.advice.api.AdviceApiCodeFileDoesNotExistException;
import nl.ou.refactoring.advice.api.AdviceApiCodePackageSpecificationNotFoundException;
import nl.ou.refactoring.advice.contracts.ArgumentEmptyException;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.contracts.ArgumentPatternException;
import nl.ou.refactoring.advice.io.GraphReaderException;
import nl.ou.refactoring.advice.io.javaParser.GraphJavaReader;
import nl.ou.refactoring.advice.io.javaParser.GraphJavaReaderResolutionProvider;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCodeAccessModifier;
import nl.ou.refactoring.advice.nodes.code.GraphNodePackage;
import nl.ou.refactoring.advice.nodes.code.GraphNodeType;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeAttribute;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperationParameterSignature;
import nl.ou.refactoring.advice.nodes.code.tokens.GraphNodeIdentifier;

/**
 * Features for managing the Code Context subgraph in a Refactoring Advice Graph
 * (RAG).
 */
public final class AdviceApiCode {
	/**
	 * Logs messages for debugging and troubleshooting.
	 */
	private static final Logger LOGGER = LogManager.getLogger(AdviceApiCode.class);

	/**
	 * A singleton instance of {@link AdviceApiCode}.
	 */
	public static final AdviceApiCode INSTANCE = new AdviceApiCode();

	/**
	 * Initialises a new instance of {@link AdviceApiCode}. This is a singleton
	 * class, so only call this constructor for the singleton instance.
	 */
	private AdviceApiCode() {
		// NOOP
	}

	/**
	 * Adds a new Class specification to the specified Refactoring Advice Graph
	 * (RAG) if it is not defined yet, otherwise returns the existing specification.
	 *
	 * @param graph       The Refactoring Advice Graph (RAG).
	 * @param packageName The name of the Package specification that should contain
	 *                    the Class specification.
	 * @param className   The name of the Class specification.
	 * @return A {@link GraphNodeClass} that represents the Class specification in
	 *         the Refactoring Advice Graph (RAG).
	 * @throws ArgumentNullException                              Thrown if graph,
	 *                                                            packageName or
	 *                                                            className is null.
	 * @throws ArgumentEmptyException                             Thrown if
	 *                                                            packageName or
	 *                                                            className is an
	 *                                                            empty string or
	 *                                                            contains only
	 *                                                            white spaces.
	 * @throws AdviceApiCodePackageSpecificationNotFoundException Thrown if the
	 *                                                            package
	 *                                                            specification with
	 *                                                            the specified
	 *                                                            package name is
	 *                                                            not found in the
	 *                                                            specified graph.
	 */
	public static GraphNodeClass computeClassSpecification(
			final Graph graph,
			final String packageName,
			final String className)
			throws ArgumentNullException, ArgumentEmptyException, AdviceApiCodePackageSpecificationNotFoundException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(packageName, "packageName");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(className, "className");
		LOGGER.debug(
				"Computing Class specification '{}' in Package '{}' in Refactoring Advice Graph (RAG) for refactoring '{}'",
				className,
				packageName,
				graph.getRefactoringName());
		final var packageNode =
				graph.getNode(packageName, GraphNodePackage.class)
						.orElseThrow(() -> new AdviceApiCodePackageSpecificationNotFoundException(graph, packageName));
		final var classNodeIdentifier = computeIdentifier(graph, className);
		return packageNode.computeClassNode(classNodeIdentifier);
	}

	/**
	 * Adds a new Field specification to the specified Refactoring Advice Graph
	 * (RAG) if it is not defined yet, otherwise returns the existing specification.
	 *
	 * @param graph                   The Refactoring Advice Graph (RAG).
	 * @param classFullyQualifiedName The Fully Qualified Name (FQN) of the Class
	 *                                specification that should contain the Field
	 *                                specification.
	 * @param fieldName               The name of the Field specification.
	 * @param fieldTypeName           The name of the Field specification's Type.
	 * @return A {@link GraphNodeAttribute} that represents the Field specification
	 *         in the Refactoring Advice Graph (RAG).
	 * @throws ArgumentNullException                              Thrown if graph,
	 *                                                            packageName or
	 *                                                            className is null.
	 * @throws ArgumentEmptyException                             Thrown if
	 *                                                            packageName or
	 *                                                            className is an
	 *                                                            empty string or
	 *                                                            contains only
	 *                                                            white spaces.
	 * @throws AdviceApiCodePackageSpecificationNotFoundException Thrown if the
	 *                                                            package
	 *                                                            specification with
	 *                                                            the specified
	 *                                                            package name is
	 *                                                            not found in the
	 *                                                            specified graph.
	 */
	public static GraphNodeAttribute computeFieldSpecification(
			final Graph graph,
			final String classFullyQualifiedName,
			final String fieldName,
			final String fieldTypeName)
			throws ArgumentNullException, ArgumentEmptyException, AdviceApiCodeClassSpecificationNotFoundException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(classFullyQualifiedName, "classFullyQualifiedName");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(fieldName, "fieldName");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(fieldTypeName, "fieldTypeName");
		LOGGER.debug(
				"Computing Field specification '{}' in Class '{}' in Refactoring Advice Graph (RAG) for refactoring '{}'",
				fieldName,
				classFullyQualifiedName,
				graph.getRefactoringName());
		final var classNode =
				graph.getNode(classFullyQualifiedName, GraphNodeClass.class)
						.orElseThrow(
								() -> new AdviceApiCodeClassSpecificationNotFoundException(
										graph,
										classFullyQualifiedName));
		final var attributeNode = classNode.computeAttributeNode(fieldName);
		final var attributeTypeNode = computeType(graph, fieldTypeName);
		attributeNode.is(attributeTypeNode);
		return attributeNode;
	}

	/**
	 * Adds a new identifier node to the Refactoring Advice Graph (RAG) if it is not
	 * defined yet, otherwise returns the existing identifier.
	 * 
	 * @param graph      The Refactoring Advice Graph (RAG) that should contain the
	 *                   identifier node.
	 * @param identifier The value of the identifier node.
	 * @return The {@link GraphNodeIdentifier} that was either added or found.
	 * @throws ArgumentNullException    Thrown if graph or identifier is null.
	 * @throws ArgumentEmptyException   Thrown if identifier is an empty string or
	 *                                  contains only white spaces.
	 * @throws ArgumentPatternException Thrown if the identifier value does not
	 *                                  conform to the format of a Java identifier.
	 */
	public static GraphNodeIdentifier computeIdentifier(Graph graph, String identifier)
			throws ArgumentNullException, ArgumentEmptyException, ArgumentPatternException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(identifier, "identifier");
		LOGGER.debug(
				"Computing identifier '{}' in Refactoring Advice Graph (RAG) for refactoring '{}'",
				identifier,
				graph.getRefactoringName());
		return GraphNodeIdentifier.computeIdentifier(graph, identifier);
	}

	/**
	 * Adds a new Method specification to the specified Refactoring Advice Graph
	 * (RAG) if it is not defined yet, otherwise returns the existing specification.
	 *
	 * @param graph                   The Refactoring Advice Graph (RAG).
	 * @param classFullyQualifiedName The Fully Qualified Name (FQN) of the Class
	 *                                specification that should contain the Method
	 *                                specification.
	 * @param methodName              The name of the Method specification.
	 * @param methodParameters        The signatures of the method parameters in the
	 *                                Method specification.
	 * @return A {@link GraphNodeOperation} that represents the Method specification
	 *         in the Refactoring Advice Graph (RAG).
	 * @throws ArgumentNullException                            Thrown if any of the
	 *                                                          arguments of this
	 *                                                          computeMethodSpecification
	 *                                                          is null.
	 * @throws ArgumentEmptyException                           Thrown if
	 *                                                          classFullyQualifiedName
	 *                                                          or methodName is an
	 *                                                          empty string or
	 *                                                          contains only white
	 *                                                          spaces.
	 * @throws AdviceApiCodeClassSpecificationNotFoundException Thrown if the Class
	 *                                                          specification could
	 *                                                          not be found.
	 */
	public static GraphNodeOperation computeMethodSpecification(
			final Graph graph,
			final String classFullyQualifiedName,
			final String methodName,
			final List<GraphNodeOperationParameterSignature> methodParameters,
			final GraphNodeCodeAccessModifier accessModifier)
			throws ArgumentNullException, ArgumentEmptyException, AdviceApiCodeClassSpecificationNotFoundException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(classFullyQualifiedName, "classFullyQualifiedName");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(methodName, "methodName");
		ArgumentGuard.requireNotNull(methodParameters, "methodParameters");
		ArgumentGuard.requireNotNull(accessModifier, "accessModifier");
		LOGGER.debug(
				"Computing Method specification '{}' in Class '{}' in Refactoring Advice Graph (RAG) for refactoring '{}'",
				methodName,
				classFullyQualifiedName,
				graph.getRefactoringName());
		final var classNode =
				graph.getNode(classFullyQualifiedName, GraphNodeClass.class)
						.orElseThrow(
								() -> new AdviceApiCodeClassSpecificationNotFoundException(
										graph,
										classFullyQualifiedName));
		return classNode.computeOperationNode(methodName, methodParameters, accessModifier);
	}

	/**
	 * Adds a new Package specification to the specified Refactoring Advice Graph
	 * (RAG) if it is not defined yet, otherwise returns the existing specification.
	 *
	 * @param graph       The Refactoring Advice Graph (RAG).
	 * @param packageName The name of the package specification that should contain
	 *                    the package specification.
	 * @return A {@link GraphNodePackage} that represents the Package specification
	 *         in the Refactoring Advice Graph (RAG).s
	 * @throws ArgumentNullException  Thrown if graph or packageName is null.
	 * @throws ArgumentEmptyException Thrown if packageName is an empty string or
	 *                                contains only white spaces.
	 */
	public static GraphNodePackage computePackageSpecification(final Graph graph, final String packageName)
			throws ArgumentNullException, ArgumentEmptyException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(packageName, "packageName");
		LOGGER.debug(
				"Computing Package specification '{}' in Refactoring Advice Graph (RAG) for refactoring '{}'",
				packageName,
				graph.getRefactoringName());
		return GraphNodePackage.parse(graph, packageName);
	}

	private static GraphNodeType computeType(Graph graph, String typeName)
			throws ArgumentNullException, ArgumentEmptyException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(typeName, "typeName");
		LOGGER.debug(
				"Computing type '{}' in Refactoring Advice Graph (RAG) for refactoring '{}'",
				typeName,
				graph.getRefactoringName());
		return graph.getNodes(GraphNodeType.class)
				.stream()
				.filter((node) -> node.getTypeName().equals(typeName))
				.findAny()
				.orElseGet(() -> new GraphNodeType(graph, typeName));
	}

	/**
	 * Reads Abstract Syntax Tree (AST) elements for a Refactoring Advice Graph
	 * (RAG) from a specified Java code file.
	 *
	 * @param graph              The Refactoring Advice Graph (RAG) that should
	 *                           contain the Abstract Syntax Tree (AST) elements.
	 * @param resolutionProvider Helps the reader resolve reference types
	 *                           encountered in the parsed code file.
	 * @param filePath           The path to the Java code file that contains the
	 *                           desired Abstract Syntax Tree (AST) elements.
	 * @throws ArgumentNullException                  Thrown if graph,
	 *                                                resolutionProvider or filePath
	 *                                                is null.
	 * @throws AdviceApiCodeFileDoesNotExistException Thrown if the specified Java
	 *                                                code file could not be found.
	 * @throws GraphReaderException                   Thrown if the specified file
	 *                                                could not be read or parsed
	 *                                                correctly.
	 */
	public static void read(
			final Graph graph,
			final GraphJavaReaderResolutionProvider resolutionProvider,
			final Path filePath)
			throws ArgumentNullException, AdviceApiCodeFileDoesNotExistException, GraphReaderException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNull(resolutionProvider, "resolutionProvider");
		ArgumentGuard.requireNotNull(filePath, "filePath");
		LOGGER.debug(
				"Reading Class from file '{}' into Refactoring Advice Graph (RAG) for refactoring '{}'",
				filePath.toString(),
				graph.getRefactoringName());
		final var fileNameFull = filePath.toString();
		final var fileName = filePath.getFileName().toString();
		try {
			final var file = new File(fileNameFull);
			if (!file.exists()) {
				throw new AdviceApiCodeFileDoesNotExistException(graph, fileNameFull);
			}
			final var reader = new BufferedReader(new FileReader(file));
			final var graphJavaReader = new GraphJavaReader(graph, resolutionProvider, reader, fileNameFull, fileName);
			graphJavaReader.read();
		} catch (FileNotFoundException exception) {
			throw new AdviceApiCodeFileDoesNotExistException(graph, fileNameFull);
		}
	}
}
