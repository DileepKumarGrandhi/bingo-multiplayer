package com.bingo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BingoCard {
    private final List<List<Integer>> numbers;
    private final Set<Integer> marked = new HashSet<>();

    public BingoCard() {
        numbers = new ArrayList<>();
        int[] starts = {1, 16, 31, 46, 61};
        for (int col = 0; col < 5; col++) {
            List<Integer> pool = new ArrayList<>();
            for (int n = starts[col]; n < starts[col] + 15; n++) pool.add(n);
            Collections.shuffle(pool);
            List<Integer> column = new ArrayList<>(pool.subList(0, 5));
            numbers.add(column);
        }

        // Store row-major so the frontend can render the card naturally.
        List<List<Integer>> rows = new ArrayList<>();
        for (int row = 0; row < 5; row++) {
            List<Integer> values = new ArrayList<>();
            for (int col = 0; col < 5; col++) values.add(numbers.get(col).get(row));
            rows.add(values);
        }
        rows.get(2).set(2, 0); // 0 represents FREE
        numbers.clear();
        numbers.addAll(rows);
        marked.add(0);
    }

    public List<List<Integer>> getNumbers() { return numbers; }
    public Set<Integer> getMarked() { return marked; }

    public void mark(int number) {
        for (List<Integer> row : numbers) {
            if (row.contains(number)) marked.add(number);
        }
    }

    public boolean hasWinningLine() {
        for (int r = 0; r < 5; r++) {
            boolean complete = true;
            for (int c = 0; c < 5; c++) {
                if (!isMarked(numbers.get(r).get(c))) { complete = false; break; }
            }
            if (complete) return true;
        }

        for (int c = 0; c < 5; c++) {
            boolean complete = true;
            for (int r = 0; r < 5; r++) {
                if (!isMarked(numbers.get(r).get(c))) { complete = false; break; }
            }
            if (complete) return true;
        }

        boolean main = true, anti = true;
        for (int i = 0; i < 5; i++) {
            if (!isMarked(numbers.get(i).get(i))) main = false;
            if (!isMarked(numbers.get(i).get(4 - i))) anti = false;
        }
        return main || anti;
    }

    private boolean isMarked(int number) {
        return number == 0 || marked.contains(number);
    }
}
