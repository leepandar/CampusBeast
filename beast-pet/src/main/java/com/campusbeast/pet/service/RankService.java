package com.campusbeast.pet.service;

import java.util.List;
import java.util.Map;

public interface RankService {

    void updateClassRank(Long classId, Long beastId, String beastName, int level, long exp);

    List<Map<String, Object>> getClassRankList(int top);

    Map<String, Object> getClassRank(Long classId);

    void updateSchoolRank(Long schoolId, String schoolName, long totalScore);

    List<Map<String, Object>> getSchoolRankList(int top);

    Map<String, Object> getSchoolRank(Long schoolId);

}
