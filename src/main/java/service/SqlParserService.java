package com.compliance.service;

import com.compliance.model.ParsedQuery;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SqlParserService {

    // Patterns SELECT *
    private static final Pattern SELECT_STAR_PATTERN =
            Pattern.compile("SELECT\\s+\\*\\s+FROM", Pattern.CASE_INSENSITIVE);

    // Pattern pour extraire le nom de la table
    private static final Pattern TABLE_NAME_PATTERN =
            Pattern.compile("FROM\\s+([a-zA-Z0-9_\\.]+)", Pattern.CASE_INSENSITIVE);

    // Pattern pour détecter les literals
    private static final Pattern LITERAL_PATTERN =
            Pattern.compile("=\\s*(\\d+|'[^']*')", Pattern.CASE_INSENSITIVE);

    // Patterns pour les hints
    private static final Pattern HINT_PATTERN =
            Pattern.compile("/\\*\\+.*?\\*/", Pattern.DOTALL);

    private static final Pattern FULL_HINT_PATTERN =
            Pattern.compile("FULL\\s*\\(\\s*([a-zA-Z0-9_]+)\\s*\\)", Pattern.CASE_INSENSITIVE);

    private static final Pattern INDEX_HINT_PATTERN =
            Pattern.compile("INDEX\\s*\\(\\s*([a-zA-Z0-9_]+)\\s*(?:,\\s*([a-zA-Z0-9_]+))?\\s*\\)",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern PARALLEL_HINT_PATTERN =
            Pattern.compile("PARALLEL\\s*\\(\\s*([a-zA-Z0-9_]+)\\s*(?:,\\s*(\\d+))?\\s*\\)",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern APPEND_HINT_PATTERN =
            Pattern.compile("APPEND", Pattern.CASE_INSENSITIVE);

    private static final Pattern USE_NL_HINT_PATTERN =
            Pattern.compile("USE_NL\\s*\\(", Pattern.CASE_INSENSITIVE);

    private static final Pattern USE_HASH_HINT_PATTERN =
            Pattern.compile("USE_HASH\\s*\\(", Pattern.CASE_INSENSITIVE);

    private static final Pattern LEADING_HINT_PATTERN =
            Pattern.compile("LEADING\\s*\\(", Pattern.CASE_INSENSITIVE);

    // Patterns pour injection SQL
    private static final Pattern SQL_INJECTION_PATTERNS[] = {
            Pattern.compile("'\\s+OR\\s+'.*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("UNION\\s+SELECT", Pattern.CASE_INSENSITIVE),
            Pattern.compile("--", Pattern.CASE_INSENSITIVE),
            Pattern.compile(";\\s*DROP\\s+", Pattern.CASE_INSENSITIVE),
            Pattern.compile(";\\s*DELETE\\s+", Pattern.CASE_INSENSITIVE),
            Pattern.compile("EXEC\\s+xp_cmdshell", Pattern.CASE_INSENSITIVE),
            Pattern.compile("sp_executesql", Pattern.CASE_INSENSITIVE)
    };

    // Patterns pour commandes DCL
    private static final Pattern DCL_PATTERNS[] = {
            Pattern.compile("\\bGRANT\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bREVOKE\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("CREATE\\s+USER", Pattern.CASE_INSENSITIVE),
            Pattern.compile("DROP\\s+USER", Pattern.CASE_INSENSITIVE),
            Pattern.compile("ALTER\\s+USER", Pattern.CASE_INSENSITIVE),
            Pattern.compile("CREATE\\s+ROLE", Pattern.CASE_INSENSITIVE),
            Pattern.compile("DROP\\s+ROLE", Pattern.CASE_INSENSITIVE)
    };

    public ParsedQuery parse(String sql) {
        ParsedQuery parsedQuery = new ParsedQuery();
        parsedQuery.setOriginalSql(sql);

        // 1. Détecter SELECT *
        Matcher starMatcher = SELECT_STAR_PATTERN.matcher(sql);
        parsedQuery.setHasSelectStar(starMatcher.find());

        // 2. Détecter les hints
        detectHints(parsedQuery, sql);

        // 3. Détecter les injections SQL
        detectSqlInjection(parsedQuery, sql);

        // 4. Détecter les commandes DCL
        detectDclCommands(parsedQuery, sql);

        // 5. Extraire le nom de la table
        Matcher tableMatcher = TABLE_NAME_PATTERN.matcher(sql);
        if (tableMatcher.find()) {
            String fullTableName = tableMatcher.group(1);
            if (fullTableName.contains(".")) {
                String[] parts = fullTableName.split("\\.");
                parsedQuery.setTableOwner(parts[0]);
                parsedQuery.setTableName(parts[1]);
            } else {
                parsedQuery.setTableOwner("COMPLIANCE");
                parsedQuery.setTableName(fullTableName);
            }
        }

        // 6. Détecter les literals
        Matcher literalMatcher = LITERAL_PATTERN.matcher(sql);
        List<String> literals = new ArrayList<>();
        while (literalMatcher.find()) {
            literals.add(literalMatcher.group(1));
        }
        parsedQuery.setLiterals(literals);

        return parsedQuery;
    }

    private void detectHints(ParsedQuery parsedQuery, String sql) {
        Matcher hintMatcher = HINT_PATTERN.matcher(sql);
        if (hintMatcher.find()) {
            parsedQuery.setHasHints(true);

            // Détecter FULL hint
            if (FULL_HINT_PATTERN.matcher(sql).find()) {
                parsedQuery.setHasFullHint(true);
                parsedQuery.addHintType("FULL");
                System.out.println("[PARSER] Hint FULL détecté");
            }

            // Détecter INDEX hint
            if (INDEX_HINT_PATTERN.matcher(sql).find()) {
                parsedQuery.setHasIndexHint(true);
                parsedQuery.addHintType("INDEX");
                System.out.println("[PARSER] Hint INDEX détecté");
            }

            // Détecter PARALLEL hint
            Matcher parallelMatcher = PARALLEL_HINT_PATTERN.matcher(sql);
            if (parallelMatcher.find()) {
                parsedQuery.setHasParallelHint(true);
                parsedQuery.addHintType("PARALLEL");
                int degree = 4;
                if (parallelMatcher.group(2) != null) {
                    degree = Integer.parseInt(parallelMatcher.group(2));
                }
                parsedQuery.setParallelDegree(degree);
                System.out.println("[PARSER] Hint PARALLEL détecté, degré: " + degree);
            }

            // Détecter APPEND hint
            if (APPEND_HINT_PATTERN.matcher(sql).find()) {
                parsedQuery.setHasAppendHint(true);
                parsedQuery.addHintType("APPEND");
                System.out.println("[PARSER] Hint APPEND détecté");
            }

            // Détecter USE_NL hint
            if (USE_NL_HINT_PATTERN.matcher(sql).find()) {
                parsedQuery.setHasUseNlHint(true);
                parsedQuery.addHintType("USE_NL");
                System.out.println("[PARSER] Hint USE_NL détecté");
            }

            // Détecter USE_HASH hint
            if (USE_HASH_HINT_PATTERN.matcher(sql).find()) {
                parsedQuery.setHasUseHashHint(true);
                parsedQuery.addHintType("USE_HASH");
                System.out.println("[PARSER] Hint USE_HASH détecté");
            }

            // Détecter LEADING hint
            if (LEADING_HINT_PATTERN.matcher(sql).find()) {
                parsedQuery.setHasLeadingHint(true);
                parsedQuery.addHintType("LEADING");
                System.out.println("[PARSER] Hint LEADING détecté");
            }
        }
    }

    private void detectSqlInjection(ParsedQuery parsedQuery, String sql) {
        for (Pattern pattern : SQL_INJECTION_PATTERNS) {
            Matcher matcher = pattern.matcher(sql);
            if (matcher.find()) {
                parsedQuery.setHasSqlInjectionPattern(true);
                parsedQuery.setInjectionPatternDetected(matcher.group());
                System.err.println("[PARSER] ALERTE: Pattern injection SQL détecté: " + matcher.group());
                break;
            }
        }
    }

    private void detectDclCommands(ParsedQuery parsedQuery, String sql) {
        for (Pattern pattern : DCL_PATTERNS) {
            Matcher matcher = pattern.matcher(sql);
            if (matcher.find()) {
                parsedQuery.setHasDclCommand(true);
                parsedQuery.setDclCommandDetected(matcher.group());
                System.err.println("[PARSER] ALERTE: Commande DCL détectée: " + matcher.group());
                break;
            }
        }
    }
}