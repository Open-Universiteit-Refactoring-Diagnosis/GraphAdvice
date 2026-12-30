package nl.ou.refactoring.advice.uml.structure;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import nl.ou.refactoring.advice.SortOrder;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.GraphNodePackage;

/**
 * A Unified Modelling Language (UML) package.
 * 
 * @param diagram     The UML Class Diagram that owns this UML package. Cannot
 *                    be null.
 * @param packageNode The package node from the Refactoring Advice Graph (RAG).
 *                    Cannot be null.
 */
public final class UMLPackage extends UMLClassDiagramElement<GraphNodePackage> {
	private static List<UMLClass> extractClasses(final UMLClassDiagram diagram, final GraphNodePackage packageNode) {
		return packageNode.getClassNodes()
				.stream()
				.map((classNode) -> new UMLClass(diagram, classNode))
				.collect(Collectors.toUnmodifiableList());
	}

	private static List<UMLPackage> extractPackages(UMLClassDiagram diagram, GraphNodePackage packageNode) {
		return packageNode.getPackageNodes()
				.stream()
				.map((packageNodeChild) -> new UMLPackage(diagram, packageNodeChild))
				.collect(Collectors.toUnmodifiableList());
	}

	private final List<UMLClass> classes;

	private final List<UMLPackage> packages;

	/**
	 * Initialises a new instance of {@link UMLPackage}.
	 * 
	 * @param diagram     The Unified Modelling Language (UML) class diagram that
	 *                    owns this package.
	 * @param packageNode The node from the Refactoring Advice Graph (RAG) that
	 *                    represents the package.
	 * @param diagramType The type of Unified Modelling Language (UML) class
	 *                    diagram.
	 * @throws ArgumentNullException Thrown if diagram or packageNode is null.
	 */
	public UMLPackage(final UMLClassDiagram diagram, final GraphNodePackage packageNode) throws ArgumentNullException {
		super(diagram, packageNode);
		this.packages = extractPackages(diagram, packageNode);
		this.classes = extractClasses(diagram, packageNode);
	}

	public UMLPackage(final UMLClassDiagram diagram, final GraphNodePackage packageNode, final List<UMLClass> classes)
			throws ArgumentNullException {
		super(diagram, packageNode);
		ArgumentGuard.requireNotNull(classes, "classes");
		this.packages = extractPackages(diagram, packageNode);
		this.classes = Collections.unmodifiableList(classes);
	}

	/**
	 * Gets the classes in the package.
	 * 
	 * @return An unmodifiable {@link Set} of classes in the package.
	 */
	public List<UMLClass> getClasses() {
		return this.classes;
	}

	public List<UMLClass> getClasses(final SortOrder sortOrder) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(sortOrder, "sortOrder");

		final var comparator = new Comparator<UMLClass>() {
			@Override
			public int compare(UMLClass o1, UMLClass o2) {
				return o1.getName().compareTo(o2.getName());
			}
		};

		return this.classes.stream().sorted(comparator).collect(Collectors.toUnmodifiableList());
	}

	@Override
	public String getName() {
		return this.codeNode.getPackageName();
	}

	/**
	 * Gets the full name of the package, including its ancestors.
	 * 
	 * @return The full name of the package, including its ancestors.
	 */
	public String getNameFull() {
		return this.codeNode.getPackageNameFull();
	}

	/**
	 * Recursively gets the leaf packages (packages that no longer have child
	 * packages) in the package tree.
	 * 
	 * @return An unmodifiable {@link Set} of leaf packages.
	 */
	public Set<UMLPackage> getPackageLeaves() {
		final var packageChildren = this.getPackages();
		if (packageChildren.size() == 0) {
			return Set.of(this); // Current package is a leaf.
		}

		final var packageLeaves = new HashSet<UMLPackage>();
		for (final var packageChild : packageChildren) {
			final var packageChildLeaves = packageChild.getPackageLeaves();
			packageLeaves.addAll(packageChildLeaves); // If the child is a leaf, it will add itself.
		}

		return Collections.unmodifiableSet(packageLeaves);
	}

	/**
	 * Gets the packages in the package.
	 * 
	 * @return An unmodifiable {@link Set} of packages in the package.
	 */
	public List<UMLPackage> getPackages() {
		return this.packages;
	}
}
