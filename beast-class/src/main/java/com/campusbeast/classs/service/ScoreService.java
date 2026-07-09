package com.campusbeast.classs.service;

import com.campusbeast.classs.entity.ScoreLog;
import com.campusbeast.classs.entity.Student;

import java.util.List;
import java.util.Map;

public interface ScoreService {

    Student addScore(Long studentId, Integer score, String source, String remark);

    void batchAddScore(List<Long> studentIds, Integer score, String source, String remark);

    List<ScoreLog> getScoreLogsByClassId(Long classId);

    List<ScoreLog> getScoreLogsByStudentId(Long studentId);

    List<Map<String, Object>> getStudentScoreTrend(Long studentId, String period);

    Map<String, Object> getClassOverview(Long classId);

}
