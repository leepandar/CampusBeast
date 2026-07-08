package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.stereotype.Component;

@Component
public class StudentFeignClientFallback implements StudentFeignClient {

    @Override
    public R<Object> getStudentById(Long id) {
        return R.error(503, "班级服务暂时不可用");
    }

    @Override
    public R<Void> addScore(Long id, Integer score) {
        return R.error(503, "班级服务暂时不可用");
    }

}
