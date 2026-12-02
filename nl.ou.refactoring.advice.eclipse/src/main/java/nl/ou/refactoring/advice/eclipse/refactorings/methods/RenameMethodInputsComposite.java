package nl.ou.refactoring.advice.eclipse.refactorings.methods;

import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.jdt.core.IMethod;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.api.mechanics.GraphOperationRename;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.contracts.ArgumentPatternException;
import nl.ou.refactoring.advice.eclipse.TypeSignatureResolver;
import nl.ou.refactoring.advice.eclipse.refactorings.GraphChangedEvent;
import nl.ou.refactoring.advice.eclipse.refactorings.RefactoringInputsComposite;
import nl.ou.refactoring.advice.nodes.code.GraphNodeType;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperation;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperationParameter;
import nl.ou.refactoring.advice.nodes.code.operations.GraphNodeOperationParameterSignature;
import nl.ou.refactoring.advice.nodes.code.tokens.GraphNodeIdentifier;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddMethod;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepRemoveMethod;

/**
 * A composite for inputs of a Rename Method refactoring.
 */
public final class RenameMethodInputsComposite extends RefactoringInputsComposite<GraphOperationRename> {
	private static final Logger LOGGER = LogManager.getLogger(RenameMethodInputsComposite.class);
	private final Label originalNameLabelWidget;
	private final Label originalNameValueLabelWidget;
	private final Label newNameLabelWidget;
	private final Text newNameTextWidget;

	/**
	 * Initialises a new instance of {@link RenameMethodInputsComposite}.
	 * 
	 * @param parent              The parent composite.
	 * @param selectedMethod      The selected method for renaming.
	 * @param graph               The Refactoring Advice Graph (RAG).
	 * @param dangersDelegate     A delegate method that inserts relevant danger
	 *                            nodes to the Refactoring Advice Graph (RAG).
	 * @param resolutionsDelegate A delegate method that inserts relevant resolution
	 *                            nodes to the Refactoring Advice Graph (RAG).
	 * @throws ArgumentNullException Thrown if parent, selectedMethod, graph,
	 *                               dangersDelegate or resolutionsDelegate is null.
	 */
	public RenameMethodInputsComposite(
			final Composite parent,
			final IMethod selectedMethod,
			final Graph graph,
			final BiConsumer<Graph, GraphOperationRename> dangersDelegate,
			final BiConsumer<Graph, GraphOperationRename> resolutionsDelegate) throws ArgumentNullException {
		super(parent, graph, dangersDelegate, resolutionsDelegate);
		ArgumentGuard.requireNotNull(selectedMethod, "selectedMethod");

		final var gridLayout = new GridLayout(2, false);
		gridLayout.marginWidth = 5;
		gridLayout.marginHeight = 5;
		this.setLayout(gridLayout);

		this.originalNameLabelWidget = new Label(this, SWT.NONE);
		this.originalNameLabelWidget.setText("Original method name:");

		this.originalNameValueLabelWidget = new Label(this, SWT.NONE);
		this.originalNameValueLabelWidget.setText(selectedMethod.getElementName());

		this.newNameLabelWidget = new Label(this, SWT.NONE);
		this.newNameLabelWidget.setText("New method name:");

		this.newNameTextWidget = new Text(this, SWT.BORDER);
		this.newNameTextWidget.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
		this.newNameTextWidget.setText(selectedMethod.getElementName());
		this.newNameTextWidget.addModifyListener(_ -> {
			try {
				final var newName = this.newNameTextWidget.getText();
				final var graphClone = graph.clone(graph.getRefactoringName());

				GraphNodeIdentifier newNameIdentifier;
				try {
					newNameIdentifier = GraphNodeIdentifier.computeIdentifier(graphClone, newName);
				} catch (ArgumentPatternException patternException) {
					this.newNameTextWidget.setBackground(new Color(255, 123, 123));
					return;
				}
				this.newNameTextWidget.setBackground(new Color(255, 255, 255));

				// Get parent Class.
				final var className = selectedMethod.getDeclaringType().getFullyQualifiedName();
				final var classNode =
						graphClone.getNode(className, GraphNodeClass.class)
								.orElseThrow(
										() -> new RuntimeException("Could not find class node '" + className + "'"));

				// Find OperationNode that matches Selected Method.
				final var operationParameterSignatures = new ArrayList<GraphNodeOperationParameterSignature>();
				final var methodParameters = selectedMethod.getParameters();
				for (final var methodParameter : methodParameters) {
					operationParameterSignatures.add(
							new GraphNodeOperationParameterSignature(
									methodParameter.getElementName(),
									TypeSignatureResolver.resolveName(methodParameter)));
				}
				final var operationNodeSelected =
						classNode.getOperationNode(selectedMethod.getElementName(), operationParameterSignatures).get();

				// Create new Method.
				final var operationNodeSelectedReturnTypeOptional = operationNodeSelected.getReturnType();
				final var operationNodeRenamedParameters =
						operationNodeSelected.getOperationParameters()
								.stream()
								.map((node) -> (GraphNodeOperationParameter) node.clone(graphClone))
								.collect(Collectors.toUnmodifiableList());
				final var operationNodeRenamed =
						new GraphNodeOperation(
								graphClone,
								newNameIdentifier,
								operationNodeRenamedParameters,
								operationNodeSelected.getAccessModifier());
				if (operationNodeSelectedReturnTypeOptional.isPresent()) {
					operationNodeRenamed.hasReturnType(
							(GraphNodeType) operationNodeSelectedReturnTypeOptional.get().clone(graphClone));
				}
				classNode.has(operationNodeRenamed);

				// Get relevant Microsteps.
				final var addMethodNode =
						graphClone.getNodes(GraphNodeMicrostepAddMethod.class).stream().findAny().get();
				addMethodNode.adds(operationNodeRenamed);
				final var removeMethodNode =
						graphClone.getNodes(GraphNodeMicrostepRemoveMethod.class).stream().findAny().get();
				removeMethodNode.removes(operationNodeSelected);

				// Mechanic
				final var renameMechanic = new GraphOperationRename(operationNodeSelected, operationNodeRenamed);

				// Insert relevant dangers.
				LOGGER.debug("Calling dangers delegate for inserting relevant danger nodes");
				this.dangersDelegate.accept(graphClone, renameMechanic);

				// Insert relevant resolutions.
				LOGGER.debug("Calling resolutions delegate for inserting relevant resolution nodes");
				this.resolutionsDelegate.accept(graphClone, renameMechanic);

				// Emit Graph Changed event.
				this.onGraphChanged(new GraphChangedEvent(graphClone));
			} catch (Exception ex) {
				ex.printStackTrace();
				LOGGER.error("Failed to update Refactoring Advice Graph", ex);
			}
		});
	}
}