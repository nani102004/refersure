package com.webapp.refermart.util;

import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class AppCollectionUtils {

    public static <T> List<T> nullSafeList(final List<T> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list;
    }

    public static <T> List<T> nullSafeImmutableList(final List<T> list) {
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(list);
    }

    public static <T> T getFirstItemFromCollection(final Collection<T> collection) {
        if (CollectionUtils.isEmpty(collection)) {
            return null;
        }
        return collection.iterator().next();
    }

    public static <T> Set<T> nullSafeSet(final Set<T> set) {
        if (CollectionUtils.isEmpty(set)) {
            return new HashSet<>();
        }
        return set;
    }

    public static <T> Set<T> nullSafeImmutableSet(final Set<T> set) {
        if (CollectionUtils.isEmpty(set)) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(set);
    }

    public static <T> Set<T> mergeSets(final Set<T> firstSet, final Set<T> secondSet) {
        return Stream.concat(nullSafeSet(firstSet).stream(), nullSafeSet(secondSet).stream())
                .collect(Collectors.toSet());

    }

}
