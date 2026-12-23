/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.railwayteam.railways.internal.compat;

import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateFlyVersionRangeTest {
    private static Properties loadProperties() throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(Path.of("gradle.properties"))) {
            properties.load(input);
        }
        return properties;
    }

    @Test
    void requiresMinecraft2641WithinThe264Line() throws Exception {
        Properties properties = loadProperties();
        VersionPredicate range = VersionPredicate.parse(properties.getProperty("minecraft_dependency_version"));

        assertFalse(range.test(Version.parse("26.4")));
        assertTrue(range.test(Version.parse("26.4.1")));
        assertTrue(range.test(Version.parse(properties.getProperty("minecraft_version"))));
        assertFalse(range.test(Version.parse("26.5-pre.1")));
        assertFalse(range.test(Version.parse("26.5")));
    }

    @Test
    void acceptsCreateBeta6010FromBuildThree() throws Exception {
        Properties properties = loadProperties();
        VersionPredicate range = VersionPredicate.parse(
            properties.getProperty("create_fabric_version_range")
        );

        assertFalse(range.test(Version.parse("6.0.9-1")));
        assertFalse(range.test(Version.parse("6.0.9-2")));
        assertFalse(range.test(Version.parse("6.0.10-1")));
        assertFalse(range.test(Version.parse("6.0.10-2")));
        assertTrue(range.test(Version.parse("6.0.10-3")));
        assertTrue(range.test(Version.parse("6.0.10")));
        assertFalse(range.test(Version.parse("6.0.11-1")));
    }
}
