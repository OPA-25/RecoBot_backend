package com.recobot.recobot.service;



import com.recobot.recobot.dto.ComparisonResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ReportStorageService {

    private List<ComparisonResult> cachedResults = new ArrayList<>();

    public void saveResults(List<ComparisonResult> results) {
        this.cachedResults = (results == null) ? new ArrayList<>() : new ArrayList<>(results);
    }

    public List<ComparisonResult> getResults() {
        return (cachedResults == null) ? Collections.emptyList() : cachedResults;
    }

    public boolean hasData() {
        return cachedResults != null && !cachedResults.isEmpty();
    }

    public void clear() {
        cachedResults = new ArrayList<>();
    }
}
