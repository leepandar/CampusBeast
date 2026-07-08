package com.campusbeast.pet.service.impl;

import com.campusbeast.pet.service.RankService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class RankServiceImpl implements RankService {

    private static final String RANK_KEY = "rank:class";
    private static final String RANK_DETAIL_KEY = "rank:class:detail:";
    private static final String SCHOOL_RANK_KEY = "rank:school";
    private static final String SCHOOL_RANK_DETAIL_KEY = "rank:school:detail:";

    private final ZSetOperations<String, String> zSetOperations;

    public RankServiceImpl(org.springframework.data.redis.core.StringRedisTemplate redisTemplate) {
        this.zSetOperations = redisTemplate.opsForZSet();
    }

    @Override
    public void updateClassRank(Long classId, Long beastId, String beastName, int level, long exp) {
        // 用 level * 10000 + exp 作为排序分数，等级权重更高
        double score = level * 10000.0 + exp;
        zSetOperations.add(RANK_KEY, String.valueOf(classId), score);

        // 存储班级详细信息
        Map<String, String> detail = new HashMap<>();
        detail.put("classId", String.valueOf(classId));
        detail.put("beastId", String.valueOf(beastId));
        detail.put("beastName", beastName);
        detail.put("level", String.valueOf(level));
        detail.put("exp", String.valueOf(exp));
        detail.put("score", String.valueOf(score));

        // 用 Hash 存储详情
        org.springframework.data.redis.core.StringRedisTemplate template =
                (org.springframework.data.redis.core.StringRedisTemplate)
                        zSetOperations.getOperations();
        if (template != null) {
            template.opsForHash().putAll(RANK_DETAIL_KEY + classId, detail);
        }

        log.debug("排行榜更新: classId={}, score={}", classId, score);
    }

    @Override
    public List<Map<String, Object>> getClassRankList(int top) {
        List<Map<String, Object>> rankList = new ArrayList<>();

        Set<ZSetOperations.TypedTuple<String>> tuples = zSetOperations.reverseRangeWithScores(RANK_KEY, 0, top - 1);
        if (tuples == null || tuples.isEmpty()) {
            return rankList;
        }

        org.springframework.data.redis.core.StringRedisTemplate template =
                (org.springframework.data.redis.core.StringRedisTemplate)
                        zSetOperations.getOperations();

        int rank = 1;
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            String classIdStr = tuple.getValue();
            Double score = tuple.getScore();
            if (classIdStr == null) continue;

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("rank", rank++);
            item.put("classId", Long.parseLong(classIdStr));
            item.put("score", score != null ? score.longValue() : 0);

            // 获取详情
            if (template != null) {
                Map<Object, Object> detail = template.opsForHash().entries(RANK_DETAIL_KEY + classIdStr);
                item.put("beastName", detail.getOrDefault("beastName", ""));
                item.put("level", detail.getOrDefault("level", "1"));
            }

            rankList.add(item);
        }

        return rankList;
    }

    @Override
    public Map<String, Object> getClassRank(Long classId) {
        Map<String, Object> result = new LinkedHashMap<>();

        Double score = zSetOperations.score(RANK_KEY, String.valueOf(classId));
        Long rank = zSetOperations.reverseRank(RANK_KEY, String.valueOf(classId));

        if (score == null) {
            return result;
        }

        result.put("classId", classId);
        result.put("score", score.longValue());
        result.put("rank", rank != null ? rank + 1 : 0);

        org.springframework.data.redis.core.StringRedisTemplate template =
                (org.springframework.data.redis.core.StringRedisTemplate)
                        zSetOperations.getOperations();
        if (template != null) {
            Map<Object, Object> detail = template.opsForHash().entries(RANK_DETAIL_KEY + classId);
            result.put("beastName", detail.getOrDefault("beastName", ""));
            result.put("level", detail.getOrDefault("level", "1"));
        }

        return result;
    }

    @Override
    public void updateSchoolRank(Long schoolId, String schoolName, long totalScore) {
        zSetOperations.add(SCHOOL_RANK_KEY, String.valueOf(schoolId), totalScore);

        Map<String, String> detail = new HashMap<>();
        detail.put("schoolId", String.valueOf(schoolId));
        detail.put("schoolName", schoolName);
        detail.put("totalScore", String.valueOf(totalScore));

        org.springframework.data.redis.core.StringRedisTemplate template =
                (org.springframework.data.redis.core.StringRedisTemplate)
                        zSetOperations.getOperations();
        if (template != null) {
            template.opsForHash().putAll(SCHOOL_RANK_DETAIL_KEY + schoolId, detail);
        }

        log.debug("学校排行榜更新: schoolId={}, score={}", schoolId, totalScore);
    }

    @Override
    public List<Map<String, Object>> getSchoolRankList(int top) {
        List<Map<String, Object>> rankList = new ArrayList<>();

        Set<ZSetOperations.TypedTuple<String>> tuples = zSetOperations.reverseRangeWithScores(SCHOOL_RANK_KEY, 0, top - 1);
        if (tuples == null || tuples.isEmpty()) {
            return rankList;
        }

        org.springframework.data.redis.core.StringRedisTemplate template =
                (org.springframework.data.redis.core.StringRedisTemplate)
                        zSetOperations.getOperations();

        int rank = 1;
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            String schoolIdStr = tuple.getValue();
            Double score = tuple.getScore();
            if (schoolIdStr == null) continue;

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("rank", rank++);
            item.put("schoolId", Long.parseLong(schoolIdStr));
            item.put("totalScore", score != null ? score.longValue() : 0);

            if (template != null) {
                Map<Object, Object> detail = template.opsForHash().entries(SCHOOL_RANK_DETAIL_KEY + schoolIdStr);
                item.put("schoolName", detail.getOrDefault("schoolName", ""));
            }

            rankList.add(item);
        }

        return rankList;
    }

    @Override
    public Map<String, Object> getSchoolRank(Long schoolId) {
        Map<String, Object> result = new LinkedHashMap<>();

        Double score = zSetOperations.score(SCHOOL_RANK_KEY, String.valueOf(schoolId));
        Long rank = zSetOperations.reverseRank(SCHOOL_RANK_KEY, String.valueOf(schoolId));

        if (score == null) {
            return result;
        }

        result.put("schoolId", schoolId);
        result.put("totalScore", score.longValue());
        result.put("rank", rank != null ? rank + 1 : 0);

        org.springframework.data.redis.core.StringRedisTemplate template =
                (org.springframework.data.redis.core.StringRedisTemplate)
                        zSetOperations.getOperations();
        if (template != null) {
            Map<Object, Object> detail = template.opsForHash().entries(SCHOOL_RANK_DETAIL_KEY + schoolId);
            result.put("schoolName", detail.getOrDefault("schoolName", ""));
        }

        return result;
    }

}
