package com.zhleon.flexisearch;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import java.util.ArrayList;
import java.util.List;

public class FlexiSearch extends ArrayAdapter<String> {

    private final List<String> originalItems;

    public FlexiSearch(Context context, int resource, List<String> items) {
        super(context, resource, new ArrayList<>(items));
        this.originalItems = new ArrayList<>(items);
    }

    @Override
    public Filter getFilter() {
        return new CustomFilter();
    }

    private class CustomFilter extends Filter {

        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults filterResults = new FilterResults();
            List<String> suggestions = new ArrayList<>();

            if (constraint != null) {
                String query = constraint.toString().toLowerCase();

                for (String item : originalItems) {
                    String lowerItem = item.toLowerCase();

                    // 1. Full text contains match
                    if (lowerItem.contains(query)) {
                        if (!suggestions.contains(item))
                            suggestions.add(item);
                        continue;
                    }

                    // 2. Word-based fuzzy match
                    String[] words = lowerItem.split("\\s+");
                    for (String word : words) {
                        int distance = calculateLevenshteinDistance(word, query);

                        if (distance <= 2 || word.contains(query)) {
                            if (!suggestions.contains(item))
                                suggestions.add(item);
                            break;
                        }
                    }
                }

                filterResults.values = suggestions;
                filterResults.count = suggestions.size();
            }

            return filterResults;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            clear();

            if (results != null && results.count > 0) {
                addAll((List<String>) results.values);
                notifyDataSetChanged();
            }
        }

        // -------- Levenshtein Distance --------

        private int calculateLevenshteinDistance(String s1, String s2) {
            int[][] dp = new int[s1.length() + 1][s2.length() + 1];

            for (int i = 0; i <= s1.length(); i++) {
                for (int j = 0; j <= s2.length(); j++) {

                    if (i == 0) {
                        dp[i][j] = j;
                    } else if (j == 0) {
                        dp[i][j] = i;
                    } else {
                        dp[i][j] = min(
                                dp[i - 1][j - 1] + (s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1),
                                dp[i - 1][j] + 1,
                                dp[i][j - 1] + 1
                        );
                    }
                }
            }

            return dp[s1.length()][s2.length()];
        }

        private int min(int a, int b, int c) {
            return Math.min(a, Math.min(b, c));
        }
    }
}
