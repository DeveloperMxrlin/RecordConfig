/*
 * Copyright (c) 2026 DeveloperMxrlin
 *
 * Licensed under the MIT License. See the LICENSE file in the project root
 * for full license information.
 *
 * SPDX-License-Identifier: MIT
 */

package mxrlin.config;

import mxrlin.config.error.Error;
import mxrlin.config.error.Result;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class Source {

    private Path path;
    private int priority;
    private String fileExt;

    public Source(Path path, int priority) {
        this.path = path;
        this.priority = priority;
    }

    public Result<InputStream> getStream() {
        if (path == null) return Result.of(1, "Path cannot be null");
        try {
            InputStream stream = Files.newInputStream(path);
            return new Result<>(stream);
        } catch (IOException e) {
            return new Result<>(new Error(101, "Stream couldn't be opened", e));
        }
    }

    public Path getPath() {
        return path;
    }

    public int getPriority() {
        return priority;
    }

    public String getFileExt() {
        if (fileExt != null && !fileExt.isEmpty()) return fileExt;
        String fileName = path.getFileName().toString();
        if (fileName.isEmpty()) return "";

        int lastSlash = Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\'));
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot <= lastSlash || lastDot == 0 || lastDot == fileName.length() - 1) {
            return "";
        }

        this.fileExt = fileName.substring(lastDot + 1).toLowerCase();
        return fileExt;
    }

    @Override
    public String toString() {
        return "Source{" +
                "path=" + path +
                ", priority=" + priority +
                '}';
    }
}
