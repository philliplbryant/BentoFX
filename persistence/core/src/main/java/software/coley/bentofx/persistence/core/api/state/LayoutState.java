package software.coley.bentofx.persistence.core.api.state;

import org.jspecify.annotations.Nullable;
import software.coley.bentofx.persistence.core.api.codec.LayoutCodec;

import java.util.List;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

/**
 * The state of a stored layout: the {@link BentoState}s a save captured, and
 * the name and group a {@link LayoutCodec} encodes with them.
 *
 * <p>The name and group travel inside the encoded layout, so a stored layout
 * copied to another machine still knows what it is called.</p>
 *
 * @param displayName the layout's human-readable name, or {@code null} when it
 * has none, as with the session layout.
 * @param bentoStates the state that makes up the layout, possibly empty.
 * Copied.
 * @param group the group the layout belongs to, or {@code null} for none.
 * @param groups the groups that exist. Empty except on the group catalog - see
 * {@code LayoutIdentifiers.GROUP_CATALOG_LAYOUT_IDENTIFIER}. Copied.
 *
 * @author Phil Bryant
 */
public record LayoutState(
		@Nullable String displayName,
		List<BentoState> bentoStates,
		@Nullable String group,
		List<String> groups
) {

	/**
	 * Canonical constructor, copying both lists so the layout is immutable.
	 */
	public LayoutState {
		requireNonNull(bentoStates, "bentoStates");
		requireNonNull(groups, "groups");
		bentoStates = List.copyOf(bentoStates);
		groups = List.copyOf(groups);
	}

	/**
	 * Constructs an ungrouped layout that is not the group catalog.
	 *
	 * @param displayName the layout's human-readable name, or {@code null} when
	 * it has none.
	 * @param bentoStates the state that makes up the layout.
	 */
	public LayoutState(
			final @Nullable String displayName,
			final List<BentoState> bentoStates
	) {
		this(displayName, bentoStates, null, List.of());
	}

	/**
	 * {@return a layout of the supplied state with no display name}, for one
	 * that is not saved under a name of its own.
	 *
	 * @param bentoStates the state that makes up the layout.
	 */
	public static LayoutState of(final List<BentoState> bentoStates) {
		return new LayoutState(null, bentoStates);
	}

	/**
	 * {@return a group catalog holding the supplied group names, which is a
	 * layout in name only: it carries no state and is never restored.}
	 *
	 * @param groups the groups that exist.
	 */
	public static LayoutState ofGroups(final List<String> groups) {
		return new LayoutState(null, List.of(), null, groups);
	}

	/**
	 * {@return an entry recording which named layout is active, which is a
	 * layout in name only: it carries no state and is never restored.}
	 *
	 * <p>Reuses {@code displayName} to carry the active layout's identifier,
	 * the same way {@link #ofGroups} reuses {@code groups} for an unrelated
	 * catalog.</p>
	 *
	 * @param layoutIdentifier the active layout's identifier, or {@code null}
	 * when no named layout is active.
	 */
	public static LayoutState ofActiveLayout(
			final @Nullable String layoutIdentifier
	) {
		return new LayoutState(layoutIdentifier, List.of());
	}

	/**
	 * {@return this layout's state under a different name and group}, for a
	 * rename or a move between groups. The state is carried over untouched
	 * rather than recaptured from whatever layout is on screen.
	 *
	 * @param displayName the name to store, or {@code null} to store none.
	 * @param group the group to store, or {@code null} for no group.
	 */
	public LayoutState withNaming(
			final @Nullable String displayName,
			final @Nullable String group
	) {
		return new LayoutState(displayName, bentoStates, group, groups);
	}

	/**
	 * {@return the layout's display name, if it has one.}
	 */
	public Optional<String> findDisplayName() {
		return Optional.ofNullable(displayName);
	}

	/**
	 * {@return the group the layout belongs to, if it belongs to one.}
	 */
	public Optional<String> findGroup() {
		return Optional.ofNullable(group);
	}
}
