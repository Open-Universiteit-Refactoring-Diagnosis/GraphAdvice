package nl.ou.refactoring.advice.uml.structure;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * A Unified Modelling Language (UML) interface.
 * 
 * @param name       The name of the interface.
 * @param operations The operations in the interface.
 */
public final record UMLInterface(String name, Collection<UMLOperation> operations) implements UMLClassDiagramElement {
	public UMLInterface {
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(name, "name");
		if (operations == null) {
			operations = Collections.unmodifiableList(List.of());
		} else if (operations instanceof List<UMLOperation>) {
			operations = Collections.unmodifiableList((List<UMLOperation>) operations);
		} else {
			operations = operations.stream().collect(Collectors.toUnmodifiableList());
		}
	}
}
