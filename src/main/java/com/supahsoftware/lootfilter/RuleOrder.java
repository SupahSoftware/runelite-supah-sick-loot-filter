package com.supahsoftware.lootfilter;

import java.util.List;

/**
 * List reordering for drag and drop. Elements are compared by identity, since
 * rules use value equality and two rules can look the same.
 */
public final class RuleOrder
{
	private RuleOrder()
	{
	}

	/**
	 * Moves {@code moving} so it sits directly before {@code target}.
	 * A null target moves it to the end. Returns false if nothing changed.
	 */
	public static <T> boolean moveBefore(List<T> list, T moving, T target)
	{
		if (moving == target)
		{
			return false;
		}

		int from = indexOf(list, moving);
		if (from < 0)
		{
			return false;
		}

		if (target != null && indexOf(list, target) < 0)
		{
			return false;
		}

		list.remove(from);
		int to = target == null ? list.size() : indexOf(list, target);
		list.add(to, moving);
		return to != from;
	}

	/**
	 * When the list is filtered, dropping below the last visible row should land right after
	 * that row, not at the very end of the full list. Returns the element that follows
	 * {@code lastVisible} in the full list, or null if it is last.
	 */
	public static <T> T elementAfter(List<T> list, T lastVisible)
	{
		int i = indexOf(list, lastVisible);
		return i >= 0 && i + 1 < list.size() ? list.get(i + 1) : null;
	}

	/**
	 * Whichever of a and b sits earlier in the list (null loses to anything, and so does an
	 * element that isn't in the list).
	 */
	public static <T> T higherPriority(List<T> list, T a, T b)
	{
		if (a == null || b == null)
		{
			return a != null ? a : b;
		}
		int ia = indexOf(list, a);
		int ib = indexOf(list, b);
		if (ia < 0 || ib < 0)
		{
			return ia >= 0 ? a : b;
		}
		return ia <= ib ? a : b;
	}

	public static <T> int indexOf(List<T> list, T element)
	{
		for (int i = 0; i < list.size(); i++)
		{
			if (list.get(i) == element)
			{
				return i;
			}
		}
		return -1;
	}
}
