package nl.ou.refactoring.advice.uml.structure;

import java.util.List;
import java.util.stream.Collectors;

import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCodeAccessModifier;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;

/**
 * A Unified Modelling Language (UML) operation.
 */
public final class UMLOperation extends UMLClassDiagramElement<GraphNodeOperation> {
	private final List<UMLOperationParameter> operationParameters;
	private final String operationReturnTypeName;
	private final UMLVisibility visibility;

	/**
	 * Initialises a new instance of {@link UMLOperation}.
	 * 
	 * @param diagram       The Unified Modelling Language (UML) diagram that owns
	 *                      this operation.
	 * @param operationNode The node from the Refactoring Advice Graph (RAG) that
	 *                      represents the operation.
	 * @throws ArgumentNullException Thrown if diagram or operationNode is null.
	 */
	public UMLOperation(final UMLClassDiagram diagram, final GraphNodeOperation operationNode)
			throws ArgumentNullException {
		super(diagram, operationNode);
		this.operationParameters =
				operationNode.getOperationParameters()
						.stream()
						.map(
								(operationParameterNode) -> new UMLOperationParameter(
										operationParameterNode.getParameterName(),
										operationParameterNode.getParameterType().getTypeName()))
						.collect(Collectors.toUnmodifiableList());
		this.operationReturnTypeName =
				operationNode.getReturnType().map((returnType) -> returnType.getTypeName()).orElse("");
		this.visibility = switch (operationNode.getAccessModifier()) {
			case GraphNodeCodeAccessModifier.PRIVATE -> UMLVisibility.PRIVATE;
			case GraphNodeCodeAccessModifier.PROTECTED -> UMLVisibility.PROTECTED;
			case GraphNodeCodeAccessModifier.PACKAGE -> UMLVisibility.PACKAGE;
			case GraphNodeCodeAccessModifier.PUBLIC -> UMLVisibility.PUBLIC;
			default -> UMLVisibility.PACKAGE; // default in Java.
		};
	}

	@Override
	public String getName() {
		return this.codeNode.getOperationName();
	}

	@Override
	public String getNameFull() {
		final var stringBuilder = new StringBuilder();
		this.codeNode.getClassNode().ifPresent((classNode) -> {
			/*
			classNode.getPackageNode().ifPresent((packageNode) -> {
				stringBuilder.append(packageNode.getPackageNameFull() + ".");
			});
			*/
			stringBuilder.append(classNode.getClassName() + "::");
		});
		stringBuilder.append(this.codeNode.getOperationName());
		return stringBuilder.toString();
	}

	/**
	 * Gets the parameters of the operation.
	 * 
	 * @return The parameters of the operation.
	 */
	public List<UMLOperationParameter> getOperationParameters() {
		return this.operationParameters;
	}

	/**
	 * Gets the name of the operation's return type.
	 * 
	 * @return The name of the operation's return type.
	 */
	public String getOperationReturnTypeName() {
		return this.operationReturnTypeName;
	}

	/**
	 * Gets the visibility of the operation.
	 * 
	 * @return The visibility of the operation.
	 */
	public UMLVisibility getVisibility() {
		return this.visibility;
	}

	@Override
	public final String toString() {
		return this.codeNode.getOperationName();
	}
}
