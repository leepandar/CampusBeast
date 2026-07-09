package com.campusbeast.classs.controller;

import com.campusbeast.classs.entity.Group;
import com.campusbeast.classs.entity.GroupMember;
import com.campusbeast.classs.service.GroupService;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/group")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping("/list")
    public R<List<Group>> list(@RequestParam Long classId) {
        return R.success(groupService.getGroupsByClassId(classId));
    }

    @GetMapping("/{id}")
    public R<Group> getById(@PathVariable Long id) {
        Group group = groupService.getById(id);
        if (group == null) {
            throw new BusinessException(404, "小组不存在");
        }
        return R.success(group);
    }

    @PostMapping
    public R<Group> create(@Validated @RequestBody CreateGroupRequest request) {
        Group group = new Group();
        group.setClassId(request.getClassId());
        group.setGroupName(request.getGroupName());
        group.setAvatar(request.getAvatar());
        group.setTotalScore(0);
        groupService.save(group);
        return R.success("小组创建成功", group);
    }

    @PutMapping("/{id}")
    public R<Group> update(@PathVariable Long id, @RequestBody UpdateGroupRequest request) {
        Group group = groupService.getById(id);
        if (group == null) {
            throw new BusinessException(404, "小组不存在");
        }
        if (request.getGroupName() != null) group.setGroupName(request.getGroupName());
        if (request.getAvatar() != null) group.setAvatar(request.getAvatar());
        groupService.updateById(group);
        return R.success("小组更新成功", group);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        groupService.removeById(id);
        return R.success("小组删除成功");
    }

    @GetMapping("/{id}/members")
    public R<List<GroupMember>> members(@PathVariable Long id) {
        return R.success(groupService.getMembersByGroupId(id));
    }

    @PostMapping("/{id}/member")
    public R<Void> addMember(@PathVariable Long id, @RequestParam @NotNull Long studentId) {
        groupService.addMember(id, studentId);
        return R.success("成员添加成功");
    }

    @DeleteMapping("/{id}/member/{studentId}")
    public R<Void> removeMember(@PathVariable Long id, @PathVariable Long studentId) {
        groupService.removeMember(id, studentId);
        return R.success("成员移除成功");
    }

    @Data
    public static class CreateGroupRequest {
        @NotNull(message = "班级ID不能为空")
        private Long classId;
        @NotBlank(message = "小组名称不能为空")
        private String groupName;
        private String avatar;
    }

    @Data
    public static class UpdateGroupRequest {
        private String groupName;
        private String avatar;
    }

}
