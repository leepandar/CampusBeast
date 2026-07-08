package com.campusbeast.auth.config;

import cn.dev33.satoken.stp.StpInterface;
import com.campusbeast.common.feign.UserFeignClient;
import com.campusbeast.common.response.R;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Configuration
public class SaTokenConfig implements StpInterface {

    private final UserFeignClient userFeignClient;

    public SaTokenConfig(UserFeignClient userFeignClient) {
        this.userFeignClient = userFeignClient;
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        List<String> permissionList = new ArrayList<>();
        return permissionList;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<String> roleList = new ArrayList<>();
        try {
            R<Object> userResponse = userFeignClient.getUserByUsername(loginId.toString());
            if (userResponse.getCode() == 200 && userResponse.getData() != null) {
                Map<String, Object> user = (Map<String, Object>) userResponse.getData();
                String role = (String) user.get("role");
                if (role != null) {
                    roleList.add(role);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return roleList;
    }

}