package nl.ou.refactoring.advice.eclipse.refactorings;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;

/**
 * A composite that displays refactoring inputs.
 * 
 * @param <T> Refactoring specific mechanics.
 */
public abstract class RefactoringInputsComposite<T> extends Composite {
	/**
	 * A delegate method that introduces relevant danger nodes to the Refactoring
	 * Advice Graph (RAG).
	 */
	protected final BiConsumer<Graph, T> dangersDelegate;

	private final Graph graph;
	private final Set<GraphChangedListener> listeners = new HashSet<>();

	/**
	 * A delegate method that introduces relevant resolution nodes to the
	 * Refactoring Advice Graph (RAG).
	 */
	protected final BiConsumer<Graph, T> resolutionsDelegate;

	/**
	 * Initialises a new instance of {@link RefactoringInputsComposite}.
	 * 
	 * @param parent              The parent composite.
	 * @param graph               The Refactoring Advice Graph (RAG).
	 * @param dangersDelegate     A delegate method that introduces relevant danger
	 *                            nodes to the Refactoring Advice Graph (RAG).
	 * @param resolutionsDelegate A delegate method that introduces relevant
	 *                            resolution nodes to the Refactoring Advice Graph
	 *                            (RAG).
	 * @throws ArgumentNullException Thrown if parent, graph, dangersDelegate or
	 *                               resolutionsDelegate is null.
	 */
	protected RefactoringInputsComposite(
			final Composite parent,
			final Graph graph,
			final BiConsumer<Graph, T> dangersDelegate,
			final BiConsumer<Graph, T> resolutionsDelegate) throws ArgumentNullException {
		super(parent, SWT.NONE);
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNull(dangersDelegate, "dangersFunction");
		ArgumentGuard.requireNotNull(resolutionsDelegate, "resolutionsDelegate");
		this.graph = graph;
		this.dangersDelegate = dangersDelegate;
		this.resolutionsDelegate = resolutionsDelegate;
	}

	/**
	 * Adds a listener for a change event if the Refactoring Advice Graph has
	 * changed.
	 * 
	 * @param listener The listener to add.
	 */
	public final void addGraphChangedListener(GraphChangedListener listener) {
		this.listeners.add(listener);
	}

	/**
	 * Gets the Refactoring Advice Graph.
	 * 
	 * @return The Refactoring Advice Graph.
	 */
	protected final Graph getGraph() {
		return this.graph;
	}

	/**
	 * Triggers a {@link GraphChangedEvent}.
	 * 
	 * @param event The triggered event.
	 */
	protected void onGraphChanged(GraphChangedEvent event) {
		for (final var listener : this.listeners) {
			listener.onGraphChanged(event);
		}
	}
}