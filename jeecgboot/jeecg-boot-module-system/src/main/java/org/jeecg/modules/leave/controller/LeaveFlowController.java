package org.jeecg.modules.leave.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.leave.entity.LeaveFlow;
import org.jeecg.modules.leave.service.ILeaveFlowService;
import org.jeecg.modules.system.util.Constants;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONObject;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 请假
 * @Author: jeecg-boot
 * @Date:   2020-05-22
 * @Version: V1.0
 */
@Api(tags="请假")
@RestController
@RequestMapping("/leave/leaveFlow")
@Slf4j
public class LeaveFlowController extends JeecgController<LeaveFlow, ILeaveFlowService> {
	@Autowired
	private ILeaveFlowService leaveFlowService;
	
	/**
	 * 分页列表查询
	 *
	 * @param leaveFlow
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "请假-分页列表查询")
	@ApiOperation(value="请假-分页列表查询", notes="请假-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(LeaveFlow leaveFlow,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<LeaveFlow> queryWrapper = QueryGenerator.initQueryWrapper(leaveFlow, req.getParameterMap());
		Page<LeaveFlow> page = new Page<LeaveFlow>(pageNo, pageSize);
		IPage<LeaveFlow> pageList = leaveFlowService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param leaveFlow
	 * @return
	 */
	@AutoLog(value = "请假-添加")
	@ApiOperation(value="请假-添加", notes="请假-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody LeaveFlow leaveFlow) {
		leaveFlowService.save(leaveFlow);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param leaveFlow
	 * @return
	 */
	@AutoLog(value = "请假-编辑")
	@ApiOperation(value="请假-编辑", notes="请假-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody LeaveFlow leaveFlow) {
		leaveFlowService.updateById(leaveFlow);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "请假-通过id删除")
	@ApiOperation(value="请假-通过id删除", notes="请假-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		leaveFlowService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "请假-批量删除")
	@ApiOperation(value="请假-批量删除", notes="请假-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.leaveFlowService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "请假-通过id查询")
	@ApiOperation(value="请假-通过id查询", notes="请假-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		LeaveFlow leaveFlow = leaveFlowService.getById(id);
		if(leaveFlow==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(leaveFlow);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param leaveFlow
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LeaveFlow leaveFlow) {
        return super.exportXls(request, leaveFlow, LeaveFlow.class, "请假");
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
        return super.importExcel(request, response, LeaveFlow.class);
    }
    
	public Map<String,Object> getLeaveMapStart(HttpServletRequest req) {
		 Map<String,Object> map = new HashMap<String, Object>();
		map.put("1", "2");
		return map;
	}
	public Object getConfirmDetail(HttpServletRequest req,String id) {
		LeaveFlow lf = leaveFlowService.getById(id);
		return lf;
	}
	public Result<?> callback(HttpServletRequest req,String id) {
		LeaveFlow lf = leaveFlowService.getById(id);
		lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		leaveFlowService.saveOrUpdate(lf);
		System.out.println("===================leaveflow====callback======================");
		return Result.ok();
	}
	public void getLeaveMapAfter(HttpServletRequest req, JSONObject data,String id,String entity) {
		String flowid = (String) data.get("flowid");
		String status = (String) data.get("status");
		LeaveFlow lf = leaveFlowService.getById(id);
		lf.setProcessid(flowid);
		lf.setSysOrgCode(status);
		leaveFlowService.saveOrUpdate(lf);
	}
	
}
