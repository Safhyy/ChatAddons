package com.safhy.chataddons;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CommandAlias {
    public static final int MAX_ARGUMENTS = 9;
    public static final int MAX_NAME_LENGTH = 32;
    public static final int MAX_VALUES_LENGTH = 512;

    public static final String PLAYER_PLACEHOLDER = "{player}";

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{(?:arg([1-9])|player)}");
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_.+:-]+");

    public enum Completion {
        NONE("None"),
        PLAYERS("Players"),
        CUSTOM("Custom");

        private final String label;

        Completion(String label) {
            this.label = label;
        }

        public String label() {
            return this.label;
        }

        public Completion next() {
            Completion[] values = values();
            return values[(ordinal() + 1) % values.length];
        }

        public static Completion byName(String name) {
            for (Completion completion : values()) {
                if (completion.name().equalsIgnoreCase(name)) {
                    return completion;
                }
            }
            return NONE;
        }
    }

    public static final class Argument {
        private Completion completion = Completion.NONE;
        private String values = "";

        public Completion completion() {
            return this.completion;
        }

        public void setCompletion(Completion value) {
            this.completion = value == null ? Completion.NONE : value;
        }

        public String values() {
            return this.values;
        }

        public void setValues(String value) {
            this.values = value == null ? "" : value;
        }

        public List<String> suggestions(boolean singleWord) {
            List<String> out = new ArrayList<>();
            for (String part : this.values.split(",")) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty() && !out.contains(trimmed) && !(singleWord && isMultiWord(trimmed))) {
                    out.add(trimmed);
                }
            }
            return out;
        }
    }

    public static int multiWordValues(String values) {
        int count = 0;
        for (String part : values.split(",")) {
            if (isMultiWord(part.trim())) {
                count++;
            }
        }
        return count;
    }

    private static boolean isMultiWord(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private String name = "";
    private String command = "";
    private final List<Argument> arguments = new ArrayList<>();

    public String name() {
        return this.name;
    }

    public void setName(String value) {
        String trimmed = value == null ? "" : value.trim();
        this.name = trimmed.startsWith("/") ? trimmed.substring(1) : trimmed;
    }

    public String command() {
        return this.command;
    }

    public void setCommand(String value) {
        this.command = value == null ? "" : value;
    }

    public boolean hasValidName() {
        return NAME.matcher(this.name).matches();
    }

    public boolean isUsable() {
        return hasValidName() && !template().isEmpty();
    }

    public int argumentCount() {
        int highest = 0;
        Matcher matcher = PLACEHOLDER.matcher(this.command);
        while (matcher.find()) {
            if (matcher.group(1) != null) {
                highest = Math.max(highest, matcher.group(1).charAt(0) - '0');
            }
        }
        return highest;
    }

    public Argument argument(int index) {
        while (this.arguments.size() <= index) {
            this.arguments.add(new Argument());
        }
        return this.arguments.get(index);
    }

    public List<Argument> arguments() {
        return this.arguments;
    }

    public boolean isLastArgument(int index) {
        return index == argumentCount() - 1;
    }

    public String expand(String input, String player) {
        String template = template();
        String rest = input == null ? "" : input.strip();
        int count = argumentCount();
        String[] values = new String[count];
        for (int i = 0; i < count; i++) {
            if (i == count - 1) {
                values[i] = rest;
                break;
            }
            int space = rest.indexOf(' ');
            values[i] = space < 0 ? rest : rest.substring(0, space);
            rest = space < 0 ? "" : rest.substring(space + 1).stripLeading();
        }
        Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String value = matcher.group(1) == null ? player : values[matcher.group(1).charAt(0) - '1'];
            matcher.appendReplacement(out, Matcher.quoteReplacement(value == null ? "" : value));
        }
        matcher.appendTail(out);
        String expanded = out.toString().strip();
        if (count == 0 && !rest.isEmpty()) {
            return expanded + " " + rest;
        }
        return expanded;
    }

    private String template() {
        String trimmed = this.command.strip();
        return trimmed.startsWith("/") ? trimmed.substring(1).stripLeading() : trimmed;
    }
}
