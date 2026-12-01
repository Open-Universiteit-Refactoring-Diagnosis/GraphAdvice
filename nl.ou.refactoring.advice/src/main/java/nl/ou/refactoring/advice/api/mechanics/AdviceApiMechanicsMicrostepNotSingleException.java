package nl.ou.refactoring.advice.api.mechanics;

import java.text.MessageFormat;

import nl.ou.refactoring.advice.api.AdviceApiException;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostep;
import nl.ou.refactoring.advice.resources.ResourceProvider;

/**
 * An exception that is thrown if the API does not find exactly one microstep of
 * a particular type in a Refactoring Advice Graph (RAG).
 */
public final class AdviceApiMechanicsMicrostepNotSingleException extends AdviceApiException {
	/**
	 * A generated serial version unique identifier.
	 */
	private static final long serialVersionUID = 3738815717191341770L;
	private final Class<? extends GraphNodeMicrostep> microstepClass;

	/**
	 * Initialises a new instance of
	 * {@link AdviceApiMechanicsMicrostepNotSingleException}.
	 * 
	 * @param microstepClass The class of the microstep node.
	 */
	public AdviceApiMechanicsMicrostepNotSingleException(Class<? extends GraphNodeMicrostep> microstepClass) {
		this.microstepClass = microstepClass;
	}

	/**
	 * Gets the class of the microstep node.
	 * 
	 * @return The class of the microstep node.
	 */
	public Class<? extends GraphNodeMicrostep> getMicrostepClass() {
		return this.microstepClass;
	}

	@Override
	public String getLocalizedMessage() {
		final var messageTemplate = ResourceProvider.ExceptionMessages.getMessageTemplate(this.getClass());
		return MessageFormat.format(messageTemplate, this.getMicrostepClass().getName());
	}
}
