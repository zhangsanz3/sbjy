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
import org.jeecg.modules.finance.entity.TfFinanceRelationship;
import org.jeecg.modules.finance.service.ITfFinanceRelationshipService;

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
 * @Description: 合作方管理
 * @Author: jeecg-boot
 * @Date:   2020-06-08
 * @Version: V1.0
 */
@Api(tags="合作方管理")
@RestController
@RequestMapping("/finance/tfFinanceRelationship")
@Slf4j
public class TfFinanceRelationshipController extends JeecgController<TfFinanceRelationship, ITfFinanceRelationshipService> {
	@Autowired
	private ITfFinanceRelationshipService tfFinanceRelationshipService;
	
	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceRelationship
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "合作方管理-分页列表查询")
	@ApiOperation(value="合作方管理-分页列表查询", notes="合作方管理-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFinanceRelationshipList")
	public Result<?> queryPageList(TfFinanceRelationship tfFinanceRelationship,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinanceRelationship> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceRelationship, req.getParameterMap());
		Page<TfFinanceRelationship> page = new Page<TfFinanceRelationship>(pageNo, pageSize);
		IPage<TfFinanceRelationship> pageList = tfFinanceRelationshipService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinanceRelationship
	 * @return
	 */
	@AutoLog(value = "合作方管理-添加")
	@ApiOperation(value="合作方管理-添加", notes="合作方管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceRelationship tfFinanceRelationship) {
		tfFinanceRelationshipService.save(tfFinanceRelationship);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfFinanceRelationship
	 * @return
	 */
	@AutoLog(value = "合作方管理-编辑")
	@ApiOperation(value="合作方管理-编辑", notes="合作方管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceRelationship tfFinanceRelationship) {
		tfFinanceRelationshipService.updateById(tfFinanceRelationship);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合作方管理-通过id删除")
	@ApiOperation(value="合作方管理-通过id删除", notes="合作方管理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		tfFinanceRelationshipService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "合作方管理-批量删除")
	@ApiOperation(value="合作方管理-批量删除", notes="合作方管理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tfFinanceRelationshipService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合作方管理-通过id查询")
	@ApiOperation(value="合作方管理-通过id查询", notes="合作方管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceRelationship tfFinanceRelationship = tfFinanceRelationshipService.getById(id);
		if(tfFinanceRelationship==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceRelationship);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfFinanceRelationship
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinanceRelationship tfFinanceRelationship) {
        return super.exportXls(request, tfFinanceRelationship, TfFinanceRelationship.class, "合作方管理");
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
        return super.importExcel(request, response, TfFinanceRelationship.class);
    }

}
