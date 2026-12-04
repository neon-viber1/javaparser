/*
 * Copyright (C) 2007-2010 Júlio Vilmar Gesser.
 * Copyright (C) 2011, 2013-2026 The JavaParser Team.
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

package com.github.javaparser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.github.javaparser.javadoc.Javadoc;
import com.github.javaparser.javadoc.JavadocBlockTag;
import com.github.javaparser.javadoc.description.JavadocDescription;
import com.github.javaparser.javadoc.description.JavadocInlineTag;
import com.github.javaparser.javadoc.description.JavadocSnippet;
import com.github.javaparser.utils.LineSeparator;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class JavadocParserTest {

    @Test
    void parseSimplestContent() {
        Assertions.assertEquals(
                new Javadoc(JavadocDescription.parseText("A simple line of text")),
                JavadocParser.parse("A simple line of text"));
    }

    @Test
    void parseEmptySingleLine() {
        Assertions.assertEquals(
                new Javadoc(JavadocDescription.parseText("")), JavadocParser.parse(LineSeparator.SYSTEM.asRawString()));
    }

    @Test
    void parseSingleLineWithSpacing() {
        assertEquals(
                new Javadoc(JavadocDescription.parseText("The line number of the first character of this Token.")),
                JavadocParser.parse(" The line number of the first character of this Token. "));
    }

    @Test
    void parseSingleLineWithNewLines() {
        assertEquals(
                new Javadoc(JavadocDescription.parseText("The string image of the token.")),
                JavadocParser.parse(
                        LineSeparator.SYSTEM + "   * The string image of the token." + LineSeparator.SYSTEM + "   "));
    }

    @Test
    void parseCommentWithNewLines() {
        String text = LineSeparator.SYSTEM + "   * The version identifier for this Serializable class."
                + LineSeparator.SYSTEM + "   * Increment only if the <i>serialized</i> form of the"
                + LineSeparator.SYSTEM + "   * class changes."
                + LineSeparator.SYSTEM + "   ";
        assertEquals(
                new Javadoc(JavadocDescription.parseText("The version identifier for this Serializable class."
                        + LineSeparator.SYSTEM + "Increment only if the <i>serialized</i> form of the"
                        + LineSeparator.SYSTEM + "class changes.")),
                JavadocParser.parse(text));
    }

    @Test
    void parseCommentWithIndentation() {
        String text = "Returns a new Token object, by default." + LineSeparator.SYSTEM
                + "   * However, if you want, you can create and return subclass objects based on the value of ofKind."
                + LineSeparator.SYSTEM + "   *"
                + LineSeparator.SYSTEM + "   *    case MyParserConstants.ID : return new IDToken(ofKind, image);"
                + LineSeparator.SYSTEM + "   *"
                + LineSeparator.SYSTEM + "   * to the following switch statement. Then you can cast matchedToken";
        assertEquals(
                new Javadoc(
                        JavadocDescription.parseText("Returns a new Token object, by default." + LineSeparator.SYSTEM
                                + "However, if you want, you can create and return subclass objects based on the value of ofKind."
                                + LineSeparator.SYSTEM + LineSeparator.SYSTEM
                                + "   case MyParserConstants.ID : return new IDToken(ofKind, image);"
                                + LineSeparator.SYSTEM + LineSeparator.SYSTEM
                                + "to the following switch statement. Then you can cast matchedToken")),
                JavadocParser.parse(text));
    }

    @Test
    void parseBlockTagsAndEmptyDescription() {
        String text = LineSeparator.SYSTEM + "   * @deprecated"
                + LineSeparator.SYSTEM + "   * @see #getEndColumn"
                + LineSeparator.SYSTEM + "   ";
        assertEquals(
                new Javadoc(JavadocDescription.parseText(""))
                        .addBlockTag(new JavadocBlockTag(JavadocBlockTag.Type.DEPRECATED, ""))
                        .addBlockTag(new JavadocBlockTag(JavadocBlockTag.Type.SEE, "#getEndColumn")),
                JavadocParser.parse(text));
    }

    @Test
    void parseBlockTagsAndProvideTagName() {
        String expectedText = LineSeparator.SYSTEM + "   * @unofficial" + LineSeparator.SYSTEM + " " + "   ";

        Javadoc underTest =
                new Javadoc(JavadocDescription.parseText("")).addBlockTag(new JavadocBlockTag("unofficial", ""));

        assertEquals(underTest, JavadocParser.parse(expectedText));
        assertEquals(1, underTest.getBlockTags().size());
        assertEquals("unofficial", underTest.getBlockTags().get(0).getTagName());
    }

    @Test
    void parseParamBlockTags() {
        String text = LineSeparator.SYSTEM
                + "     * Add a field to this and automatically add the import of the type if needed"
                + LineSeparator.SYSTEM + "     *"
                + LineSeparator.SYSTEM + "     * @param typeClass the type of the field"
                + LineSeparator.SYSTEM + "     *       @param name the name of the field"
                + LineSeparator.SYSTEM + "     * @param modifiers the modifiers like {@link Modifier#PUBLIC}"
                + LineSeparator.SYSTEM + "     * @return the {@link FieldDeclaration} created"
                + LineSeparator.SYSTEM + "     ";
        Javadoc res = JavadocParser.parse(text);
        assertEquals(
                new Javadoc(JavadocDescription.parseText(
                                "Add a field to this and automatically add the import of the type if needed"))
                        .addBlockTag(JavadocBlockTag.createParamBlockTag("typeClass", "the type of the field"))
                        .addBlockTag(JavadocBlockTag.createParamBlockTag("name", "the name of the field"))
                        .addBlockTag(JavadocBlockTag.createParamBlockTag(
                                "modifiers", "the modifiers like {@link Modifier#PUBLIC}"))
                        .addBlockTag(new JavadocBlockTag(
                                JavadocBlockTag.Type.RETURN, "the {@link FieldDeclaration} created")),
                res);
    }

    @Test
    void parseMultilineParamBlockTags() {
        String text = LineSeparator.SYSTEM
                + "     * Add a field to this and automatically add the import of the type if needed"
                + LineSeparator.SYSTEM + "     *"
                + LineSeparator.SYSTEM + "     * @param typeClass the type of the field"
                + LineSeparator.SYSTEM + "     *     continued in a second line"
                + LineSeparator.SYSTEM + "     * @param name the name of the field"
                + LineSeparator.SYSTEM + "     * @param modifiers the modifiers like {@link Modifier#PUBLIC}"
                + LineSeparator.SYSTEM + "     * @return the {@link FieldDeclaration} created"
                + LineSeparator.SYSTEM + "     ";
        Javadoc res = JavadocParser.parse(text);
        assertEquals(
                new Javadoc(JavadocDescription.parseText(
                                "Add a field to this and automatically add the import of the type if needed"))
                        .addBlockTag(JavadocBlockTag.createParamBlockTag(
                                "typeClass",
                                "the type of the field" + LineSeparator.SYSTEM + "    continued in a second line"))
                        .addBlockTag(JavadocBlockTag.createParamBlockTag("name", "the name of the field"))
                        .addBlockTag(JavadocBlockTag.createParamBlockTag(
                                "modifiers", "the modifiers like {@link Modifier#PUBLIC}"))
                        .addBlockTag(new JavadocBlockTag(
                                JavadocBlockTag.Type.RETURN, "the {@link FieldDeclaration} created")),
                res);
    }

    @Test
    void lineStartingWithAtInsideMultilineInlineTagIsNotABlockTag() {
        String src = String.join(
                "\n",
                "class A {",
                "    /**",
                "     * Override it like this:",
                "     * {@code",
                "     * @Override",
                "     * public String toString() { return \"A\"; }",
                "     * }",
                "     *",
                "     * @param x the value, e.g. {@code",
                "     *   @Deprecated int y;",
                "     * }",
                "     * @return nothing",
                "     */",
                "    String m(int x) { return null; }",
                "}");
        Javadoc javadoc = StaticJavaParser.parse(src)
                .getType(0)
                .getMethods()
                .get(0)
                .getJavadoc()
                .get();
        String eol = LineSeparator.SYSTEM.asRawString();

        assertEquals(
                Arrays.asList(
                        new JavadocSnippet("Override it like this:" + eol),
                        new JavadocInlineTag(
                                "code",
                                JavadocInlineTag.Type.CODE,
                                eol + "@Override" + eol + "public String toString() { return \"A\"; }" + eol)),
                javadoc.getDescription().getElements());

        assertEquals(2, javadoc.getBlockTags().size());
        JavadocBlockTag param = javadoc.getBlockTags().get(0);
        assertEquals(JavadocBlockTag.Type.PARAM, param.getType());
        assertEquals("x", param.getName().get());
        assertEquals(
                Arrays.asList(
                        new JavadocSnippet("the value, e.g. "),
                        new JavadocInlineTag("code", JavadocInlineTag.Type.CODE, eol + "  @Deprecated int y;" + eol)),
                param.getContent().getElements());
        JavadocBlockTag returnTag = javadoc.getBlockTags().get(1);
        assertEquals(JavadocBlockTag.Type.RETURN, returnTag.getType());
        assertEquals("nothing", returnTag.getContent().toText());
        assertFalse(javadoc.getBlockTags().stream()
                .anyMatch(t -> t.getType() == JavadocBlockTag.Type.UNKNOWN
                        || t.getTagName().equals("Override")
                        || t.getTagName().equals("Deprecated")));
    }

    @Test
    void lineStartingWithAtInsideMultilineInlineTagInDescriptionOnly() {
        String text = LineSeparator.SYSTEM + "   * Use it like this: {@code"
                + LineSeparator.SYSTEM + "   * @Override"
                + LineSeparator.SYSTEM + "   * void run() { }"
                + LineSeparator.SYSTEM + "   * }"
                + LineSeparator.SYSTEM + "   ";
        Javadoc javadoc = JavadocParser.parse(text);

        assertEquals(Collections.emptyList(), javadoc.getBlockTags());
        assertEquals(
                Arrays.asList(
                        new JavadocSnippet("Use it like this: "),
                        new JavadocInlineTag(
                                "code",
                                JavadocInlineTag.Type.CODE,
                                LineSeparator.SYSTEM + "@Override" + LineSeparator.SYSTEM + "void run() { }"
                                        + LineSeparator.SYSTEM)),
                javadoc.getDescription().getElements());
    }

    @Test
    void inlineTagKeepsBalancedNestedBraces() {
        assertEquals(
                Arrays.asList(
                        new JavadocSnippet("a "),
                        new JavadocInlineTag("code", JavadocInlineTag.Type.CODE, " x { y } z"),
                        new JavadocSnippet(" b")),
                JavadocDescription.parseText("a {@code x { y } z} b").getElements());
    }

    @Test
    void inlineTagWithUnbalancedBracesEndsAtFirstClosingBrace() {
        assertEquals(
                Collections.singletonList(new JavadocInlineTag("code", JavadocInlineTag.Type.CODE, " a { b")),
                JavadocDescription.parseText("{@code a { b}").getElements());
    }

    @Test
    void unterminatedInlineTagDoesNotHideFollowingBlockTag() {
        Javadoc javadoc = JavadocParser.parse("Text {@code" + LineSeparator.SYSTEM + "@param x y");

        assertEquals(1, javadoc.getBlockTags().size());
        JavadocBlockTag param = javadoc.getBlockTags().get(0);
        assertEquals(JavadocBlockTag.Type.PARAM, param.getType());
        assertEquals("x", param.getName().get());
        assertEquals("y", param.getContent().toText());
        assertEquals("Text {@code", javadoc.getDescription().toText());
    }

    @Test
    void unclosedInlineTagDoesNotHideFollowingBlockTagsWithClosingBraces() {
        String text =
                "Text {@code" + LineSeparator.SYSTEM + "@param x see {@link Foo}" + LineSeparator.SYSTEM + "@return r";
        Javadoc javadoc = JavadocParser.parse(text);

        assertEquals(
                new Javadoc(JavadocDescription.parseText("Text {@code"))
                        .addBlockTag(JavadocBlockTag.createParamBlockTag("x", "see {@link Foo}"))
                        .addBlockTag(new JavadocBlockTag(JavadocBlockTag.Type.RETURN, "r")),
                javadoc);
        assertEquals(
                Collections.singletonList(new JavadocSnippet("Text {@code")),
                javadoc.getDescription().getElements());
        assertEquals(
                Arrays.asList(
                        new JavadocSnippet("see "), new JavadocInlineTag("link", JavadocInlineTag.Type.LINK, " Foo")),
                javadoc.getBlockTags().get(0).getContent().getElements());
    }

    @Test
    void closedMultilineInlineTagAfterUnclosedInlineTagStillProtectsItsLines() {
        String text = "Text {@code"
                + LineSeparator.SYSTEM + "@param x like {@code"
                + LineSeparator.SYSTEM + "@Override"
                + LineSeparator.SYSTEM + "}";
        Javadoc javadoc = JavadocParser.parse(text);

        assertEquals(
                new Javadoc(JavadocDescription.parseText("Text {@code"))
                        .addBlockTag(JavadocBlockTag.createParamBlockTag(
                                "x", "like {@code" + LineSeparator.SYSTEM + "@Override" + LineSeparator.SYSTEM + "}")),
                javadoc);
    }

    @Test
    void blockTagAfterClosedInlineTag() {
        Javadoc javadoc = JavadocParser.parse("{@code x}" + LineSeparator.SYSTEM + "@see Foo");

        assertEquals(
                new Javadoc(JavadocDescription.parseText("{@code x}"))
                        .addBlockTag(new JavadocBlockTag(JavadocBlockTag.Type.SEE, "Foo")),
                javadoc);
        assertEquals(
                Collections.singletonList(new JavadocInlineTag("code", JavadocInlineTag.Type.CODE, " x")),
                javadoc.getDescription().getElements());
    }

    @Test
    void protectedLineIdenticalToLaterBlockTagLine() {
        String text = "{@code"
                + LineSeparator.SYSTEM + "@see Foo"
                + LineSeparator.SYSTEM + "}"
                + LineSeparator.SYSTEM + "@see Foo";
        Javadoc javadoc = JavadocParser.parse(text);

        assertEquals(
                Collections.singletonList(new JavadocBlockTag(JavadocBlockTag.Type.SEE, "Foo")),
                javadoc.getBlockTags());
        assertEquals(
                Collections.singletonList(new JavadocInlineTag(
                        "code", JavadocInlineTag.Type.CODE, LineSeparator.SYSTEM + "@see Foo" + LineSeparator.SYSTEM)),
                javadoc.getDescription().getElements());
    }

    @Test
    void startsWithAsteriskEmpty() {
        assertEquals(-1, JavadocParser.startsWithAsteriskOrMdSlash(""));
    }

    @Test
    void startsWithAsteriskNoAsterisk() {
        assertEquals(-1, JavadocParser.startsWithAsteriskOrMdSlash(" ciao"));
    }

    @Test
    void startsWithAsteriskAtTheBeginning() {
        assertEquals(0, JavadocParser.startsWithAsteriskOrMdSlash("* ciao"));
    }

    @Test
    void startsWithAsteriskAfterSpaces() {
        assertEquals(3, JavadocParser.startsWithAsteriskOrMdSlash("   * ciao"));
    }
}
