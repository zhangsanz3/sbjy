package org.jeecg.modules.flow.controller;

import java.util.Arrays;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.flow.entity.TsFlowformtask;
import org.jeecg.modules.flow.service.ITsFlowformtaskService;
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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

 /**
 * @Description: ts_flowformtask
 * @Author: jeecg-boot
 * @Date:   2020-06-13
 * @Version: V1.0
 */
@Api(tags="ts_flowformtask")
@RestController
@RequestMapping("/finance/tsFlowformtask")
@Slf4j
public class TsFlowformtaskController extends JeecgController<TsFlowformtask, ITsFlowformtaskService> {
	@Autowired
	private ITsFlowformtaskService tsFlowformtaskService;
	
	/**
	 * 分页列表查询
	 *
	 * @param tsFlowformtask
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "ts_flowformtask-分页列表查询")
	@ApiOperation(value="ts_flowformtask-分页列表查询", notes="ts_flowformtask-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TsFlowformtask tsFlowformtask,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TsFlowformtask> queryWrapper = QueryGenerator.initQueryWrapper(tsFlowformtask, req.getParameterMap());
		Page<TsFlowformtask> page = new Page<TsFlowformtask>(pageNo, pageSize);
		IPage<TsFlowformtask> pageList = tsFlowformtaskService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tsFlowformtask
	 * @return
	 */
	@AutoLog(value = "ts_flowformtask-添加")
	@ApiOperation(value="ts_flowformtask-添加", notes="ts_flowformtask-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TsFlowformtask tsFlowformtask) {
		tsFlowformtaskService.save(tsFlowformtask);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tsFlowformtask
	 * @return
	 */
	@AutoLog(value = "ts_flowformtask-编辑")
	@ApiOperation(value="ts_flowformtask-编辑", notes="ts_flowformtask-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TsFlowformtask tsFlowformtask) {
		tsFlowformtaskService.updateById(tsFlowformtask);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "ts_flowformtask-通过id删除")
	@ApiOperation(value="ts_flowformtask-通过id删除", notes="ts_flowformtask-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		tsFlowformtaskService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "ts_flowformtask-批量删除")
	@ApiOperation(value="ts_flowformtask-批量删除", notes="ts_flowformtask-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tsFlowformtaskService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "ts_flowformtask-通过id查询")
	@ApiOperation(value="ts_flowformtask-通过id查询", notes="ts_flowformtask-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TsFlowformtask tsFlowformtask = tsFlowformtaskService.getById(id);
		if(tsFlowformtask==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tsFlowformtask);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tsFlowformtask
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TsFlowformtask tsFlowformtask) {
        return super.exportXls(request, tsFlowformtask, TsFlowformtask.class, "ts_flowformtask");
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
        return super.importExcel(request, response, TsFlowformtask.class);
    }

}
