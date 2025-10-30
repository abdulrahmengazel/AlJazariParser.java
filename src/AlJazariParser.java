/*
 * AlJazariParser — Line Syntax Validator
 * --------------------------------------
 * This class checks whether a single line of AlJazari assembly code is valid.
 * It returns:
 *      - null     → if the line is valid
 *      - String   → a human-readable English error message if invalid
 *
 * NOTE:
 *   - This parser intentionally does NOT use: split(), trim(), substring(), regex.
 *   - It follows the assignment rule: only manual character scanning is allowed.
 *
 * SPDX-License-Identifier: MIT
 */

import java.util.ArrayList;

public class AlJazariParser {

    // Commands that require 2 operands
    private static final String[] CMD_OP2 = {"ATM", "TOP", "CRP", "CIK", "BOL", "VE", "VEY"};

    // Commands that require 1 operand
    private static final String[] CMD_OP1 = {"DEG", "OKU", "YAZ"};

    // Commands that require 1 address operand (ETIKET1..ETIKET10)
    private static final String[] CMD_ADR = {"DE", "DED", "DB", "DBE", "DK", "DKE", "D"};

    /**
     * Manual string comparison (no .equals() used).
     */
    private static boolean strEq(String a, String b) {
        if (a.length() != b.length()) return false;
        for (int i = 0; i < a.length(); i++)
            if (a.charAt(i) != b.charAt(i)) return false;
        return true;
    }

    /**
     * Check if x is contained in the given array.
     */
    private static boolean inSet(String x, String[] set) {
        for (int i = 0; i < set.length; i++)
            if (strEq(x, set[i])) return true;
        return false;
    }

    /**
     * Check if character is a decimal digit.
     */
    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    /**
     * Convert decimal string to integer.
     * Returns -1 if the string contains non-digits or overflows.
     */
    private static int parseDecOrNeg1(String s) {
        if (s.length() == 0) return -1;
        int v = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!isDigit(c)) return -1;
            int d = c - '0';
            v = v * 10 + d;
            if (v < 0) return -1; // overflow protection
        }
        return v;
    }

    /**
     * Valid number for literal or memory index: 0..255.
     */
    private static boolean is8bitNumber(String s) {
        int v = parseDecOrNeg1(s);
        return v >= 0 && v <= 255;
    }

    /**
     * Check if operand is like [123] where 123 is 0..255.
     */
    private static boolean isBracketed8bit(String s) {
        if (s.length() < 3) return false;
        if (s.charAt(0) != '[' || s.charAt(s.length() - 1) != ']') return false;

        // Extract inside without substring/trim
        String inner = "";
        for (int i = 1; i < s.length() - 1; i++)
            inner = inner + s.charAt(i);

        return is8bitNumber(inner);
    }

    /**
     * Check if token is a valid ETIKET1..ETIKET10 address (no colon).
     */
    private static boolean adresMi(String t) {
        if (t.length() < 7 || t.length() > 8) return false; // ETIKET + 1..2 digits
        return t.startsWith("ETIKET") && etiketNumValid(t);
    }

    /**
     * Extract and validate the numeric part of ETIKET#
     */
    private static boolean etiketNumValid(String t) {
        String num = "";
        for (int i = 6; i < t.length(); i++)
            num = num + t.charAt(i);

        int v = parseDecOrNeg1(num);
        return v >= 1 && v <= 10;
    }

    /**
     * Check if token is a LABEL (ETIKET#:)
     */
    private static boolean etiketMi(String tok) {
        if (tok.length() == 0 || tok.charAt(tok.length() - 1) != ':') return false;

        // Remove trailing colon manually
        String name = "";
        for (int i = 0; i < tok.length() - 1; i++)
            name = name + tok.charAt(i);

        return adresMi(name);
    }

    /**
     * Valid operand: Register, number, or memory access.
     */
    private static boolean opMi(String x) {
        if (strEq(x, "AX") || strEq(x, "BX") || strEq(x, "CX") || strEq(x, "DX")) return true;
        return is8bitNumber(x) || isBracketed8bit(x);
    }

    /**
     * Check number of expected tokens after index.
     */
    private static boolean expectCount(ArrayList<String> toks, int from, int need) {
        return (toks.size() - from) == need;
    }

    /**
     * Validate one line of code.
     */
    public static String validateLine(String line) {
        ArrayList<String> t = splitAt(line);
        if (t.isEmpty()) return null; // Empty line OK

        int k = 0;

        // Check if first token is a label
        if (etiketMi(t.get(0))) {
            k = 1;
            if (t.size() == 1)
                return "Label found but no command (example: 'ETIKET1:' cannot stand alone).";
        } else if (looksLikeLabel(t.get(0))) {
            return "Invalid label: '" + t.get(0) + "' (Expected ETIKET1..ETIKET10 followed by ':').";
        }

        String cmd = t.get(k);

        // 2 operand instructions
        if (inSet(cmd, CMD_OP2)) {
            if (!expectCount(t, k + 1, 2))
                return "Command '" + cmd + "' requires 2 operands.";
            if (!opMi(t.get(k + 1)))
                return "Invalid first operand: '" + t.get(k + 1) + "'.";
            if (!opMi(t.get(k + 2)))
                return "Invalid second operand: '" + t.get(k + 2) + "'.";
            return null;
        }

        // 1 operand instructions
        if (inSet(cmd, CMD_OP1)) {
            if (!expectCount(t, k + 1, 1))
                return "Command '" + cmd + "' requires 1 operand.";
            if (!opMi(t.get(k + 1)))
                return "Invalid operand: '" + t.get(k + 1) + "'.";
            return null;
        }

        // Address instructions
        if (inSet(cmd, CMD_ADR)) {
            if (!expectCount(t, k + 1, 1))
                return "Command '" + cmd + "' requires 1 address.";
            if (!adresMi(t.get(k + 1)))
                return "Invalid address: '" + t.get(k + 1) + "' (Expected ETIKET1..ETIKET10).";
            return null;
        }

        return "Unknown command: '" + cmd + "'.";
    }

    /**
     * Helps detect malformed labels to show clearer error messages.
     */
    private static boolean looksLikeLabel(String s) {
        if (s.endsWith(":")) return true;
        return s.startsWith("ETIKET");
    }

    /**
     * Split tokens manually (whitespace collapsed).
     */
    private static ArrayList<String> splitAt(String s) {
        ArrayList<String> out = new ArrayList<>();
        String w = "";
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == ' ' || ch == '\t') {
                if (!w.isEmpty()) {
                    out.add(w);
                    w = "";
                }
            } else {
                w = w + ch;
            }
        }
        if (!w.isEmpty()) out.add(w);
        return out;
    }
}