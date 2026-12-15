package nl.ou.refactoring.advice.uml.structure;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
import nl.ou.refactoring.advice.nodes.code.GraphNodePackage;

/**
 * A Unified Modelling Language (UML) package.
 * 
 * @param diagram     The UML Class Diagram that owns this UML package. Cannot
 *                    be null.
 * @param packageNode The package node from the Refactoring Advice Graph (RAG).
 *                    Cannot be null.
 * @param name        The name of the UML package. Cannot be null, an empty
 *                    string, or a string that contains only white spaces.
 * @param packages    The packages in the UML package. If null, defaults to an
 *                    empty set.
 * @param classes     The classes in the UML package. If null, defaults to an
 *                    empty set.
 */
public final record UMLPackage(UMLClassDiagram diagram, GraphNodePackage packageNode, String name,
		Collection<UMLPackage> packages, Collection<UMLClass> classes) implements UMLClassDiagramElement {
	public UMLPackage {
		ArgumentGuard.requireNotNull(diagram, "diagram");
		ArgumentGuard.requireNotNull(packageNode, "packageNode");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(name, "name");
		if (packages == null) {
			packages = Set.of();
		} else {
			packages = Collections.unmodifiableCollection(packages);
		}
		if (classes == null) {
			classes = Set.of();
		} else {
			classes = Collections.unmodifiableCollection(classes);
		}
	}

	@Override
	public GraphNodeCode getCodeNode() {
		return this.packageNode();
	}

	@Override
	public UMLClassDiagram getDiagram() {
		return this.diagram();
	}
	
	@Override
	public final String toString() {
		return this.packageNode.getPackageName();
	}
}
