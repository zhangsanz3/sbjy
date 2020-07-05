package org.jeecg.modules.position.controller;

import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.flow.entity.FlowInterface;
import org.jeecg.modules.position.entity.FlowPositionUser;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

 /**
 * @Description: 流程职务人员表
 * @Author: jeecg-boot
 * @Date:   2020-05-28
 * @Version: V1.0
 */
@Api(tags="流程职务人员表")
@RestController
@RequestMapping("/position")
@Slf4j
public class FlowPositionUserController extends JeecgController<FlowPositionUser, IFlowPositionUserService> {
	@Autowired
	private IFlowPositionUserService flowPositionUserService;
	
	/**
	 * 分页列表查询
	 *
	 * @param flowPositionUser
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "流程职务人员表-分页列表查询")
	@ApiOperation(value="流程职务人员表-分页列表查询", notes="流程职务人员表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(FlowPositionUser flowPositionUser,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<FlowPositionUser> queryWrapper = QueryGenerator.initQueryWrapper(flowPositionUser, req.getParameterMap());
		Page<FlowPositionUser> page = new Page<FlowPositionUser>(pageNo, pageSize);
		IPage<FlowPositionUser> pageList = flowPositionUserService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param flowPositionUser
	 * @return
	 */
	@AutoLog(value = "流程职务人员表-添加")
	@ApiOperation(value="流程职务人员表-添加", notes="流程职务人员表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody FlowPositionUser flowPositionUser) {
		flowPositionUserService.save(flowPositionUser);
		return Result.ok("添加成功！");
	}
	/**
	 *   添加
	 *
	 * @param flowPositionUser
	 * @return
	 */
	@AutoLog(value = "流程职务人员表-添加")
	@ApiOperation(value="流程职务人员表-添加", notes="流程职务人员表-添加")
	@PostMapping(value = "/listadd")
	public Result<?> add(@RequestBody List<FlowPositionUser> flowPositionUser) {
		if(flowPositionUser.size()>0) {
			String id = flowPositionUser.get(0).getDepartid();
			flowPositionUserService.remove(new LambdaQueryWrapper<FlowPositionUser>().eq(FlowPositionUser::getDepartid, id));
			flowPositionUserService.saveBatch(flowPositionUser);
		}
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param flowPositionUser
	 * @return
	 */
	@AutoLog(value = "流程职务人员表-编辑")
	@ApiOperation(value="流程职务人员表-编辑", notes="流程职务人员表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody FlowPositionUser flowPositionUser) {
		flowPositionUserService.updateById(flowPositionUser);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "流程职务人员表-通过id删除")
	@ApiOperation(value="流程职务人员表-通过id删除", notes="流程职务人员表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		flowPositionUserService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "流程职务人员表-批量删除")
	@ApiOperation(value="流程职务人员表-批量删除", notes="流程职务人员表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.flowPositionUserService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "流程职务人员表-通过id查询")
	@ApiOperation(value="流程职务人员表-通过id查询", notes="流程职务人员表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		FlowPositionUser flowPositionUser = flowPositionUserService.getById(id);
		if(flowPositionUser==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(flowPositionUser);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param flowPositionUser
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FlowPositionUser flowPositionUser) {
        return super.exportXls(request, flowPositionUser, FlowPositionUser.class, "流程职务人员表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FlowPositionUser.class);
    }

}
