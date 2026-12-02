package nl.ou.refactoring.advice.nlp;

import nl.ou.refactoring.advice.GraphPath;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostep;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAdd;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddClass;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddField;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddMethod;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemove;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveField;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;

/**
 * Diagnostics of a Refactoring Advice Graph (RAG) to determine what kind of
 * graph the Natural Language Processor is dealing with and to improve the
 * generated result.
 */
public final class NLPGraphDiagnostics {
	private static boolean isRenameRefactoring(
			GraphNodeMicrostepAdd microstepAdd,
			GraphNodeMicrostepRemove microstepRemove) {
		switch (microstepAdd) {
			case GraphNodeMicrostepAddClass _: {
				return false; // TODO Rename of classes is not yet supported.
			}
			case GraphNodeMicrostepAddField microstepAddField: {
				if (!(microstepRemove instanceof GraphNodeMicrostepRemoveField)) {
					return false; // TODO Throw exception? This is unexpected.
				}
				return isRenameRefactoring(microstepAddField, (GraphNodeMicrostepRemoveField) microstepRemove);
			}
			case GraphNodeMicrostepAddMethod microstepAddMethod: {
				if (!(microstepRemove instanceof GraphNodeMicrostepRemoveMethod)) {
					return false; // TODO Throw exception? This is unexpected.
				}
				return isRenameRefactoring(microstepAddMethod, (GraphNodeMicrostepRemoveMethod) microstepRemove);
			}
			default:
				return false;
		}
	}

	private static boolean isRenameRefactoring(
			GraphNodeMicrostepAddField microstepAddField,
			GraphNodeMicrostepRemoveField microstepRemoveField) {
		final var attributeAddedOptional = microstepAddField.getAttributeNode();
		if (attributeAddedOptional.isEmpty()) {
			return false; // TODO Throw exception? This is unexpected. Checking whether a refactoring has
							// a rename mechanic should not be executed during construction.
		}
		final var attributeAddedNode = attributeAddedOptional.get();
		final var attributeAddedDeclaringClassOptional = attributeAddedNode.getClassNode();
		if (attributeAddedDeclaringClassOptional.isEmpty()) {
			return false; // TODO Throw exception? This is unexpected. Orphaned operation nodes are
							// undesirable, they should always have a declaring class, right?
		}
		final var attributeAddedDeclaringClassNode = attributeAddedDeclaringClassOptional.get();

		// TODO throw exception like add method?
		final var attributeRemovedNodeOptional = microstepRemoveField.getAttributeNode();
		if (attributeRemovedNodeOptional.isEmpty()) {
			return false; // TODO Throw exception? This is unexpected. Checking whether a refactoring has
							// a rename mechanic should not be executed during construction.
		}
		final var attributeRemovedNode = attributeRemovedNodeOptional.get();
		final var attributeRemovedDeclaringClassOptional = attributeRemovedNode.getClassNode();
		if (attributeRemovedDeclaringClassOptional.isEmpty()) {
			return false; // TODO Throw exception? This is unexpected. Orphaned operation nodes are
							// undesirable, they should always have a declaring class, right?
		}
		final var attributeRemovedDeclaringClassNode = attributeRemovedDeclaringClassOptional.get();

		return attributeAddedDeclaringClassNode.equals(attributeRemovedDeclaringClassNode);
	}

	private static boolean isRenameRefactoring(
			GraphNodeMicrostepAddMethod microstepAddMethod,
			GraphNodeMicrostepRemoveMethod microstepRemoveMethod) {
		final var operationAddedOptional = microstepAddMethod.getOperationNode();
		if (operationAddedOptional.isEmpty()) {
			return false; // TODO Throw exception? This is unexpected. Checking whether a refactoring has
							// a rename mechanic should not be executed during construction.
		}
		final var operationAddedNode = operationAddedOptional.get();
		final var operationAddedDeclaringClassOptional = operationAddedNode.getClassNode();
		if (operationAddedDeclaringClassOptional.isEmpty()) {
			return false; // TODO Throw exception? This is unexpected. Orphaned operation nodes are
							// undesirable, they should always have a declaring class, right?
		}
		final var operationAddedDeclaringClassNode = operationAddedDeclaringClassOptional.get();

		// TODO make optional or throw exception like add method?
		final var operationRemovedNode = microstepRemoveMethod.getOperationNode();
		final var operationRemovedDeclaringClassOptional = operationRemovedNode.getClassNode();
		if (operationRemovedDeclaringClassOptional.isEmpty()) {
			return false; // TODO Throw exception? This is unexpected. Orphaned operation nodes are
							// undesirable, they should always have a declaring class, right?
		}
		final var operationRemovedDeclaringClassNode = operationRemovedDeclaringClassOptional.get();

		return operationAddedDeclaringClassNode.equals(operationRemovedDeclaringClassNode);
	}

	/**
	 * Determines whether the Natural Language Processor is dealing with a Rename
	 * refactoring.
	 * 
	 * @param graphPath The path through the Refactoring Advice Graph (RAG) from the
	 *                  start node to a relevant result.
	 * @return A boolean that indicates whether the Refactoring Advice Graph (RAG)
	 *         concerns a rename.
	 */
	public static boolean isRenameRefactoring(GraphPath graphPath) {
		final var graphPathSegments = graphPath.getSegments();
		for (final var graphPathSegment : graphPathSegments) {
			final var nodeCurrent = graphPathSegment.getNode();
			if (nodeCurrent instanceof GraphNodeMicrostep) {
				final var microstep = (GraphNodeMicrostep) nodeCurrent;
				final var microstepsRelated = microstep.getRelated();

				if (microstepsRelated.size() != 1) {
					return false;
				}
				final var microstepRelated = microstepsRelated.stream().findAny().get();
				if (microstep instanceof GraphNodeMicrostepAdd
						&& microstepRelated instanceof GraphNodeMicrostepRemove) {
					return isRenameRefactoring(
							(GraphNodeMicrostepAdd) microstep,
							(GraphNodeMicrostepRemove) microstepRelated);
				}
				// Check the inverse in case the refactoring mechanics are reversed.
				if (microstep instanceof GraphNodeMicrostepRemove
						&& microstepRelated instanceof GraphNodeMicrostepAdd) {
					return isRenameRefactoring(
							(GraphNodeMicrostepAdd) microstepRelated,
							(GraphNodeMicrostepRemove) microstep);
				}
			}
		}
		return false;
	}

	/**
	 * Initialises a new instance of {@link NLPGraphDiagnostics}. Scoped to
	 * "private" because the Class is intended to be static.
	 */
	private NLPGraphDiagnostics() {
	}
}
