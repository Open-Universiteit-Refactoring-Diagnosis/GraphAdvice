package nl.ou.refactoring.advice.contracts;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collection;
import java.util.Set;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ArgumentGuardTests {
	@Test
	@DisplayName("Should throw an exception if a value is null (cannot be null)")
	public void requireNotNullWithNullTest() {
		final Object valueNull = null;
		ArgumentNullException exception = Assertions.assertThrowsExactly(ArgumentNullException.class, () -> {
			ArgumentGuard.requireNotNull(valueNull, "valueNull");
		});
		Assertions.assertEquals("valueNull", exception.getParameterName());
	}

	@Test
	@DisplayName("Should not throw an exception if a value is not null (cannot be null)")
	public void requireNotNullWithNotNullTest() {
		final Object valueNotNull = "test";
		Assertions.assertDoesNotThrow(() -> {
			ArgumentGuard.requireNotNull(valueNotNull, "valueNotNull");
		});
	}

	@Test
	@DisplayName("Should throw an exception if an array value is null (cannot be null or an empty array)")
	public void requireNotNullOrEmptyWithArrayNullTest() {
		final String[] valueNull = null;
		ArgumentNullException exception = Assertions.assertThrowsExactly(ArgumentNullException.class, () -> {
			ArgumentGuard.requireNotNullOrEmpty(valueNull, "valueNull");
		});
		Assertions.assertEquals("valueNull", exception.getParameterName());
	}

	@Test
	@DisplayName("Should throw an exception if an array value is an empty array (cannot be null or an empty array)")
	public void requireNotNullOrEmptyWithArrayEmptyTest() {
		final String[] valueEmpty = {};
		ArgumentEmptyException exception = Assertions.assertThrowsExactly(ArgumentEmptyException.class, () -> {
			ArgumentGuard.requireNotNullOrEmpty(valueEmpty, "valueEmpty");
		});
		Assertions.assertEquals("valueEmpty", exception.getParameterName());
	}

	@Test
	@DisplayName("Should not throw an exception if an array value is not null and not an empty array (cannot be null or an empty array)")
	public void requireNotNullOrEmptyArrayNotNullOrEmptyTest() {
		final String[] value = { "Test" };
		ArgumentGuard.requireNotNullOrEmpty(value, "value");
		Assertions.assertTrue(true);
	}

	@Test
	@DisplayName("Should throw an exception if a collection value is null (cannot be null or an empty collection)")
	public void requireNotNullOrEmptyWithCollectionNullTest() {
		final Collection<String> valueNull = null;
		ArgumentNullException exception = Assertions.assertThrowsExactly(ArgumentNullException.class, () -> {
			ArgumentGuard.requireNotNullOrEmpty(valueNull, "valueNull");
		});
		Assertions.assertEquals("valueNull", exception.getParameterName());
	}

	@Test
	@DisplayName("Should throw an exception if a collection value is an empty collection (cannot be null or an empty collection)")
	public void requireNotNullOrEmptyWithCollectionEmptyTest() {
		final Collection<String> valueEmpty = Set.of();
		ArgumentEmptyException exception = Assertions.assertThrowsExactly(ArgumentEmptyException.class, () -> {
			ArgumentGuard.requireNotNullOrEmpty(valueEmpty, "valueEmpty");
		});
		Assertions.assertEquals("valueEmpty", exception.getParameterName());
	}

	@Test
	@DisplayName("Should not throw an exception if a collection value is not null and not an empty collection (cannot be null or an empty collection)")
	public void requireNotNullOrEmptyCollectionNotNullOrEmptyTest() {
		final Collection<String> value = Set.of("Test");
		ArgumentGuard.requireNotNullOrEmpty(value, "value");
		Assertions.assertTrue(true);
	}

	@Test
	@DisplayName("Should throw an exception if a value is null (cannot be null, empty or contain only white spaces)")
	public void requireNotNullEmptyOrWhiteSpaceWithNullTest() {
		final String valueNull = null;
		ArgumentNullException exception = Assertions.assertThrowsExactly(ArgumentNullException.class, () -> {
			ArgumentGuard.requireNotNullEmptyOrWhiteSpace(valueNull, "valueNull");
		});
		Assertions.assertEquals("valueNull", exception.getParameterName());
	}

	@Test
	@DisplayName("Should throw an exception if a value is empty (cannot be null, empty or contain only white spaces)")
	public void requireNotNullEmptyOrWhiteSpaceWithEmptyTest() {
		final String valueEmpty = "";
		ArgumentEmptyException exception = Assertions.assertThrowsExactly(ArgumentEmptyException.class, () -> {
			ArgumentGuard.requireNotNullEmptyOrWhiteSpace(valueEmpty, "valueEmpty");
		});
		Assertions.assertEquals("valueEmpty", exception.getParameterName());
	}

	@Test
	@DisplayName("Should throw an exception if a value contains only white spaces (cannot be null, empty or contain only white spaces)")
	public void requireNotNullEmptyOrWhiteSpaceWithWhiteSpaceTest() {
		final String valueWhiteSpace = " ";
		ArgumentEmptyException exception = Assertions.assertThrowsExactly(ArgumentEmptyException.class, () -> {
			ArgumentGuard.requireNotNullEmptyOrWhiteSpace(valueWhiteSpace, "valueWhiteSpace");
		});
		Assertions.assertEquals("valueWhiteSpace", exception.getParameterName());
	}

	@Test
	@DisplayName("Should not throw an exception if a value is not null, not empty and does not contain only white space (cannot be null, empty or contain only white spaces)")
	public void requireNotNullEmptyOrWhiteSpaceWithValidTest() {
		final String valueValid = "valid";
		Assertions.assertDoesNotThrow(() -> {
			ArgumentGuard.requireNotNullEmptyOrWhiteSpace(valueValid, "valueValid");
		});
	}

	@Test
	@DisplayName("Should require a pattern for a parameter value and succeed with a valid value")
	public void requirePatternSucceedsTest() {
		final var value = "abc123";
		final var pattern = Pattern.compile("^[a-z0-9]*$");
		assertDoesNotThrow(() -> {
			ArgumentGuard.requirePattern(value, pattern, "test");
		});
	}

	@Test
	@DisplayName("Should require a pattern for a parameter value and fail with an invalid value")
	public void requirePatternFailsTest() {
		final var value = "abc 123";
		final var pattern = Pattern.compile("^[a-z0-9]*$");
		assertThrows(ArgumentPatternException.class, () -> {
			ArgumentGuard.requirePattern(value, pattern, "test");
		});
	}

	@Test
	@DisplayName("Should require a pattern for a parameter value and fail with a null value")
	public void requirePatternFailsWithNullTest() {
		final String value = null;
		final var pattern = Pattern.compile("^[a-z0-9]*$");
		assertThrows(ArgumentPatternException.class, () -> {
			ArgumentGuard.requirePattern(value, pattern, "test");
		});
	}
}