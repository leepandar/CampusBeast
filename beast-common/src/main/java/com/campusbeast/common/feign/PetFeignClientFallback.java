package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PetFeignClientFallback implements PetFeignClient {

    @Override
    public R<Object> getBeastByClassId(Long classId) {
        return R.error(503, "神兽服务暂时不可用");
    }

    @Override
    public R<Object> getBeastById(Long id) {
        return R.error(503, "神兽服务暂时不可用");
    }

    @Override
    public R<Object> addExp(Long classId, Map<String, Object> request) {
        return R.error(503, "神兽服务暂时不可用");
    }

    @Override
    public R<Object> getAllBeasts() {
        return R.error(503, "神兽服务暂时不可用");
    }

}