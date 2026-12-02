package nl.ou.refactoring.advice.eclipse.refactorings;

import java.util.function.BiConsumer;

import org.eclipse.jdt.core.IJavaElement;
import org.eclipse.swt.widgets.Composite;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;

/**
 * Represents a refactoring in the Eclipse plug-in.
 * 
 * @param <T> Refactoring specific mechanics.
 */
public abstract class Refactoring<T> {
	protected final BiConsumer<Graph, T> dangersDelegate;
	private final Graph graph;
	protected final BiConsumer<Graph, T> resolutionsDelegate;
	private final IJavaElement selectedElement;

	/**
	 * Initialises a new instance of {@link Refactoring}.
	 * 
	 * @param graph               The Refactoring Advice Graph (RAG) that contains
	 *                            the microsteps of the refactoring.
	 * @param selectedElement     The selected element.
	 * @param dangersDelegate     A delegate method that inserts relevant danger
	 *                            nodes to the Refactoring Advice Graph (RAG).
	 * @param resolutionsDelegate A delegate method that inserts relevant resolution
	 *                            nodes to the Refactoring Advice Graph (RAG).
	 * @throws ArgumentNullException Thrown if graph, selectedElement,
	 *                               dangersDelegate or resolutionsDelegate is null.
	 */
	protected Refactoring(
			final Graph graph,
			final IJavaElement selectedElement,
			final BiConsumer<Graph, T> dangersDelegate,
			final BiConsumer<Graph, T> resolutionsDelegate) throws ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNull(selectedElement, "selectedElement");
		ArgumentGuard.requireNotNull(dangersDelegate, "dangersDelegate");
		ArgumentGuard.requireNotNull(resolutionsDelegate, "resolutionsDelegate");
		this.graph = graph;
		this.selectedElement = selectedElement;
		this.dangersDelegate = dangersDelegate;
		this.resolutionsDelegate = resolutionsDelegate;
	}

	/**
	 * Creates the composite with inputs for configuring the refactoring.
	 * 
	 * @param parent The parent composite.
	 * @return The composite with inputs for configuring the refactoring.
	 * @throws ArgumentNullException Thrown if parent is null.
	 */
	public abstract RefactoringInputsComposite<T> createComposite(Composite parent) throws ArgumentNullException;

	/**
	 * Gets the Refactoring Advice Graph that contains the Refactoring Advice.
	 * 
	 * @return The Refactoring Advice Graph that contains the Refactoring Advice.
	 */
	public final Graph getGraph() {
		return this.graph;
	}

	/**
	 * Gets the selected element for the refactoring.
	 * 
	 * @return The selected element for the refactoring.
	 */
	public final IJavaElement getSelectedElement() {
		return this.selectedElement;
	}
}