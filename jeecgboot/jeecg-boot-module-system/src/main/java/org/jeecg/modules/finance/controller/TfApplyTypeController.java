package org.jeecg.modules.finance.controller;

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
import org.jeecg.modules.finance.entity.TfApplyType;
import org.jeecg.modules.finance.service.ITfApplyTypeService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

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
import org.jeecg.common.aspect.annotation.PermissionData;

 /**
 * @Description: 请示类型树表
 * @Author: jeecg-boot
 * @Date:   2020-06-07
 * @Version: V1.0
 */
@Api(tags="请示类型树表")
@RestController
@RequestMapping("/finance/tfApplyType")
@Slf4j
public class TfApplyTypeController extends JeecgController<TfApplyType, ITfApplyTypeService> {
	@Autowired
	private ITfApplyTypeService tfApplyTypeService;
	
	/**
	 * 分页列表查询
	 *
	 * @param tfApplyType
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "请示类型树表-分页列表查询")
	@ApiOperation(value="请示类型树表-分页列表查询", notes="请示类型树表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TfApplyType tfApplyType,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfApplyType> queryWrapper = QueryGenerator.initQueryWrapper(tfApplyType, req.getParameterMap());
		Page<TfApplyType> page = new Page<TfApplyType>(pageNo, pageSize);
		IPage<TfApplyType> pageList = tfApplyTypeService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfApplyType
	 * @return
	 */
	@AutoLog(value = "请示类型树表-添加")
	@ApiOperation(value="请示类型树表-添加", notes="请示类型树表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfApplyType tfApplyType) {
		tfApplyTypeService.save(tfApplyType);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfApplyType
	 * @return
	 */
	@AutoLog(value = "请示类型树表-编辑")
	@ApiOperation(value="请示类型树表-编辑", notes="请示类型树表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfApplyType tfApplyType) {
		tfApplyTypeService.updateById(tfApplyType);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "请示类型树表-通过id删除")
	@ApiOperation(value="请示类型树表-通过id删除", notes="请示类型树表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		tfApplyTypeService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "请示类型树表-批量删除")
	@ApiOperation(value="请示类型树表-批量删除", notes="请示类型树表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tfApplyTypeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "请示类型树表-通过id查询")
	@ApiOperation(value="请示类型树表-通过id查询", notes="请示类型树表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfApplyType tfApplyType = tfApplyTypeService.getById(id);
		if(tfApplyType==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfApplyType);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfApplyType
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfApplyType tfApplyType) {
        return super.exportXls(request, tfApplyType, TfApplyType.class, "请示类型树表");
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
        return super.importExcel(request, response, TfApplyType.class);
    }

}
