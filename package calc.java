package calc;

import java.io.*;
import java.util.*;

public class Calc {
    public static void main(String[] args) throws Exception {
        BufferedReader d = new BufferedReader(new InputStreamReader(System.in));
        String sIn;

        try {
            System.out.println("Enter an expression to calculate. Supported numbers, operators +,-,*,/,^,% and parentheses ( and ):");
            sIn = d.readLine();
            sIn = opn(sIn);
            System.out.println(calculate(sIn));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Convert the input string to Reverse Polish Notation (RPN)
     * @param sIn input string
     * @return output string in RPN
     */
    private static String opn(String sIn) throws Exception {
        StringBuilder sbOut = new StringBuilder();
        Deque<Character> ops = new ArrayDeque<Character>();
        int n = sIn.length();

        for (int i = 0; i < n; ) {
            char c = sIn.charAt(i);

            // skip whitespace
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            // number (including optional unary + or -) or decimal point
            if (Character.isDigit(c) || c == '.' || ((c == '+' || c == '-') && (i == 0 || sIn.charAt(i - 1) == '(' || isOp(sIn.charAt(i - 1))))) {
                int j = i;
                // include leading sign if present
                if (sIn.charAt(j) == '+' || sIn.charAt(j) == '-') {
                    sbOut.append(sIn.charAt(j));
                    j++;
                }
                boolean hasDigits = false;
                while (j < n && (Character.isDigit(sIn.charAt(j)) || sIn.charAt(j) == '.')) {
                    sbOut.append(sIn.charAt(j));
                    j++;
                    hasDigits = true;
                }
                if (!hasDigits) {
                    throw new Exception("Invalid character in expression");
                }
                sbOut.append(' ');
                i = j;
                continue;
            }

            // operator
            if (isOp(c)) {
                while (!ops.isEmpty()) {
                    char top = ops.peekLast();
                    if (!isOp(top)) break;
                    boolean rightAssoc = (c == '^');
                    int pc = opPrior(c);
                    int pt = opPrior(top);
                    if ((rightAssoc && pc < pt) || (!rightAssoc && pc <= pt)) {
                        sbOut.append(top).append(' ');
                        ops.removeLast();
                    } else {
                        break;
                    }
                }
                ops.addLast(c);
                i++;
                continue;
            }

            // left parenthesis
            if (c == '(') {
                ops.addLast(c);
                i++;
                continue;
            }

            // right parenthesis
            if (c == ')') {
                while (!ops.isEmpty() && ops.peekLast() != '(') {
                    sbOut.append(ops.removeLast()).append(' ');
                }
                if (ops.isEmpty()) {
                    throw new Exception("Bracket parsing error. Check the expression.");
                }
                // pop the '('
                ops.removeLast();
                i++;
                continue;
            }

            // unknown character
            throw new Exception("Invalid character in expression");
        }

        // pop remaining operators
        while (!ops.isEmpty()) {
            char top = ops.removeLast();
            if (top == '(' || top == ')') {
                throw new Exception("Bracket parsing error. Check the expression.");
            }
            sbOut.append(top).append(' ');
        }

        return sbOut.toString().trim();
    }

    /**
     * Check whether the current character is an operator
     */
    private static boolean isOp(char c) {
        switch (c) {
            case '-':
            case '+':
            case '*':
            case '/':
            case '^':
            case '%':
                return true;
        }
        return false;
    }

    /**
     * Return operator precedence
     * @param op char
     * @return byte
     */
    private static byte opPrior(char op) {
        switch (op) {
            case '^':
                return 3;
            case '*':
            case '/':
            case '%':
                return 2;
        }
        return 1; // + and - remain
    }

    /**
     * Evaluate an expression written in Reverse Polish Notation
     * @param sIn
     * @return double result
     */
    private static double calculate(String sIn) throws Exception {
        double dA = 0, dB = 0;
        String sTmp;
        Deque<Double> stack = new ArrayDeque<Double>();
        StringTokenizer st = new StringTokenizer(sIn);
        while(st.hasMoreTokens()) {
            try {
                sTmp = st.nextToken().trim();
                if (1 == sTmp.length() && isOp(sTmp.charAt(0))) {
                    if (stack.size() < 2) {
                        throw new Exception("Insufficient operands on stack for operation " + sTmp);
                    }
                    dB = stack.pop();
                    dA = stack.pop();
                    switch (sTmp.charAt(0)) {
                        case '+':
                            dA += dB;
                            break;
                        case '-':
                            dA -= dB;
                            break;
                        case '/':
                            dA /= dB;
                            break;
                        case '*':
                            dA *= dB;
                            break;
                        case '%':
                            dA %= dB;
                            break;
                        case '^':
                            dA = Math.pow(dA, dB);
                            break;
                        default:
                            throw new Exception("Invalid operation " + sTmp);
                    }
                    stack.push(dA);
                } else {
                    dA = Double.parseDouble(sTmp);
                    stack.push(dA);
                }
            } catch (Exception e) {
                throw new Exception("Invalid character in expression");
            }
        }

        if (stack.size() > 1) {
            throw new Exception("Number of operators does not match number of operands");
        }

        return stack.pop();
    }
}