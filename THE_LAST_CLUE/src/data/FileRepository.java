package data;

import exception.DataAccessException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import model.ResultRecord;

public class FileRepository implements Repository<ResultRecord> {
    private final Path file;

    public FileRepository(String fileName) { this.file = Paths.get(fileName); }
    public FileRepository() { this("history.csv"); }

    private String toLine(int id, ResultRecord r) {
        return id + "|" + r.getDetective() + "|" + r.getCaseTitle() + "|" + r.getScore()
             + "|" + r.isSolved() + "|" + r.getPlayedAt();
    }

    @Override public void add(ResultRecord r) throws DataAccessException {
        List<ResultRecord> all = findAll();
        int id = all.isEmpty() ? 1 : all.get(all.size() - 1).getId() + 1;
        try {
            Files.write(file, (toLine(id, r) + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) { throw new DataAccessException("Could not save result", e); }
    }

    @Override public List<ResultRecord> findAll() throws DataAccessException {
        List<ResultRecord> list = new ArrayList<>();
        if (!Files.exists(file)) return list;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] f = line.split("\\|", -1);
                if (f.length < 6) continue;
                try {
                    list.add(new ResultRecord(Integer.parseInt(f[0]), f[1], f[2],
                        Integer.parseInt(f[3]), Boolean.parseBoolean(f[4]), f[5]));
                } catch (NumberFormatException ignored) { /* skip damaged line */ }
            }
        } catch (IOException e) { throw new DataAccessException("Could not read history", e); }
        return list;
    }

    @Override public boolean delete(int id) throws DataAccessException {
        List<ResultRecord> all = findAll();
        List<String> keep = new ArrayList<>();
        boolean found = false;
        for (ResultRecord r : all) {
            if (r.getId() == id) found = true; else keep.add(toLine(r.getId(), r));
        }
        try { Files.write(file, keep, StandardCharsets.UTF_8); }
        catch (IOException e) { throw new DataAccessException("Could not update history", e); }
        return found;
    }
}
