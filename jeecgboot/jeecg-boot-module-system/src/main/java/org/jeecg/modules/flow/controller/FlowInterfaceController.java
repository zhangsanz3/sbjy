package org.jeecg.modules.flow.controller;

import java.util.Arrays;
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
import org.jeecg.modules.flow.entity.FlowInterface;
import org.jeecg.modules.flow.service.IFlowInterfaceService;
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
 * @Description: 工作流接口
 * @Author: jeecg-boot
 * @Date:   2020-05-19
 * @Version: V1.0
 */
@Api(tags="工作流接口")
@RestController
@RequestMapping("/flow/flowInterface")
@Slf4j
public class FlowInterfaceController extends JeecgController<FlowInterface, IFlowInterfaceService> {
	@Autowired
	private IFlowInterfaceService flowInterfaceService;
	
	/**
	 * 分页列表查询
	 *
	 * @param flowInterface
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "工作流接口-分页列表查询")
	@ApiOperation(value="工作流接口-分页列表查询", notes="工作流接口-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(FlowInterface flowInterface,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<FlowInterface> queryWrapper = QueryGenerator.initQueryWrapper(flowInterface, req.getParameterMap());
		Page<FlowInterface> page = new Page<FlowInterface>(pageNo, pageSize);
		IPage<FlowInterface> pageList = flowInterfaceService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param flowInterface
	 * @return
	 */
	@AutoLog(value = "工作流接口-添加")
	@ApiOperation(value="工作流接口-添加", notes="工作流接口-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody FlowInterface flowInterface) {
		flowInterfaceService.save(flowInterface);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param flowInterface
	 * @return
	 */
	@AutoLog(value = "工作流接口-编辑")
	@ApiOperation(value="工作流接口-编辑", notes="工作流接口-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody FlowInterface flowInterface) {
		flowInterfaceService.updateById(flowInterface);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工作流接口-通过id删除")
	@ApiOperation(value="工作流接口-通过id删除", notes="工作流接口-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		flowInterfaceService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "工作流接口-批量删除")
	@ApiOperation(value="工作流接口-批量删除", notes="工作流接口-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.flowInterfaceService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工作流接口-通过id查询")
	@ApiOperation(value="工作流接口-通过id查询", notes="工作流接口-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		FlowInterface flowInterface = flowInterfaceService.getById(id);
		if(flowInterface==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(flowInterface);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param flowInterface
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FlowInterface flowInterface) {
        return super.exportXls(request, flowInterface, FlowInterface.class, "工作流接口");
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
        return super.importExcel(request, response, FlowInterface.class);
    }
	/**
	 * 启动后的方法修改fowlstatus
	 * 
	 * @param id
	 * @param processEntity
	 */
	private void OptFlowStatusafter(HttpServletRequest request,JSONObject data,String id, String processEntity) {
		String Entity = processEntity.split("_")[0];
		try {
			Class c = Class.forName(Entity);
			Object o = c.newInstance();
			o = flowInterfaceService.getById(id);
			//o.setprocessid(id);
			//o.setflowstatus(data.get("flowid"));
			//saveOrUpdate(o);
		} catch (Exception e) {
			throw new RuntimeException(e.getMessage());
		}
	}
}
