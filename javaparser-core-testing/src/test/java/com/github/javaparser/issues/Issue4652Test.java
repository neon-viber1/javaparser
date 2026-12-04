/*
 * Copyright (C) 2013-2026 The JavaParser Team.
 *
 * This file is part of JavaParser.
 *
 * JavaParser can be used either under the terms of
 * a) the GNU Lesser General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 * b) the terms of the Apache License
 *
 * You should have received a copy of both licenses in LICENCE.LGPL and
 * LICENCE.APACHE. Please refer to those files for details.
 *
 * JavaParser is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 */

package com.github.javaparser.issues;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.comments.Comment;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class Issue4652Test {

    private static final String REGISTER_PROCESSOR = "    void registerProcessor() {\n"
            + "        // comment one\n"
            + "        int a = 1;\n"
            + "        /* comment two */\n"
            + "        int b = 2;\n"
            + "    }\n";

    private static final String VALID_SHUTDOWN = "    void shutdown() {\n"
            + "        if (a != null) {\n"
            + "            a.shutdown(false);\n"
            + "        }\n"
            + "    }\n";

    // Same as VALID_SHUTDOWN, but the "}" closing the "if" block is missing.
    private static final String BROKEN_SHUTDOWN =
            "    void shutdown() {\n" + "        if (a != null) {\n" + "            a.shutdown(false);\n" + "    }\n";

    private static List<String> containedComments(ParseResult<CompilationUnit> result) {
        MethodDeclaration method = result.getResult().get().findAll(MethodDeclaration.class).stream()
                .filter(m -> m.getNameAsString().equals("registerProcessor"))
                .findFirst()
                .get();
        return method.getAllContainedComments().stream()
                .map(Comment::getContent)
                .collect(Collectors.toList());
    }

    @Test
    void commentsAreAttributedInValidSource() {
        ParseResult<CompilationUnit> result =
                new JavaParser().parse("class A {\n" + REGISTER_PROCESSOR + "\n" + VALID_SHUTDOWN + "}\n");

        assertTrue(result.isSuccessful());
        List<String> comments = containedComments(result);
        assertEquals(2, comments.size());
        assertTrue(comments.contains(" comment one"));
        assertTrue(comments.contains(" comment two "));
    }

    @Test
    void sameMethodInAnotherValidFileHasSameCommentCount() {
        ParseResult<CompilationUnit> first =
                new JavaParser().parse("class A {\n" + REGISTER_PROCESSOR + "\n" + VALID_SHUTDOWN + "}\n");
        ParseResult<CompilationUnit> second = new JavaParser()
                .parse("class B {\n    int x;\n\n" + REGISTER_PROCESSOR + "\n" + VALID_SHUTDOWN
                        + "\n    void other() {}\n}\n");

        assertTrue(first.isSuccessful());
        assertTrue(second.isSuccessful());
        assertEquals(containedComments(first).size(), containedComments(second).size());
    }

    @Test
    void commentsAreCollectedButNotAttributedWhenParseHasProblems() {
        ParseResult<CompilationUnit> result = new JavaParser()
                .parse("class A {\n" + REGISTER_PROCESSOR + "\n" + BROKEN_SHUTDOWN + "\n    void other() {}\n}\n");

        assertFalse(result.isSuccessful());
        assertFalse(result.getProblems().isEmpty());
        // Error recovery still yields a CompilationUnit, but comments are not attributed to its nodes.
        assertTrue(result.getResult().isPresent());
        assertTrue(containedComments(result).isEmpty());

        // The comments are still available through the comments collection of the parse result.
        List<String> collected = result.getCommentsCollection().get().getComments().stream()
                .map(Comment::getContent)
                .collect(Collectors.toList());
        assertEquals(2, collected.size());
        assertTrue(collected.contains(" comment one"));
        assertTrue(collected.contains(" comment two "));
    }
}
