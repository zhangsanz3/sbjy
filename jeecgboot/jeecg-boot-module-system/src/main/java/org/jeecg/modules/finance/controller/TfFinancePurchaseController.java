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
import org.jeecg.modules.finance.entity.TfFinanceIncome;
import org.jeecg.modules.finance.entity.TfFinancePurchase;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfFinancePurchaseService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.system.util.Constants;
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
 * @Description: 采购
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Api(tags="采购")
@RestController
@RequestMapping("/finance/tfFinancePurchase")
@Slf4j
public class TfFinancePurchaseController extends JeecgController<TfFinancePurchase, ITfFinancePurchaseService> {
	@Autowired
	private ITfFinancePurchaseService tfFinancePurchaseService;
	@Autowired
	private IFinanceService financeService;
	/**
	 * 分页列表查询
	 *
	 * @param tfFinancePurchase
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "采购-分页列表查询")
	@ApiOperation(value="采购-分页列表查询", notes="采购-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFinancePurchaseList")
	public Result<?> queryPageList(TfFinancePurchase tfFinancePurchase,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinancePurchase> queryWrapper = QueryGenerator.initQueryWrapper(tfFinancePurchase, req.getParameterMap());
		
		Page<TfFinancePurchase> page = new Page<TfFinancePurchase>(pageNo, pageSize);
		IPage<TfFinancePurchase> pageList = tfFinancePurchaseService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinancePurchase
	 * @return
	 */
	@AutoLog(value = "采购-添加")
	@ApiOperation(value="采购-添加", notes="采购-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinancePurchase tfFinancePurchase) {
		tfFinancePurchase.setTffpNum(System.currentTimeMillis()+"");
		tfFinancePurchaseService.save(tfFinancePurchase);
		return Result.ok("添加成功！");
	}

	 /**
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfFinancePurchase tfFinancePurchase) {
		 tfFinancePurchaseService.updateById(tfFinancePurchase);
		 return Result.ok("成功!");
	 }



	/**
	 *  编辑
	 *
	 * @param tfFinancePurchase
	 * @return
	 */
	@AutoLog(value = "采购-编辑")
	@ApiOperation(value="采购-编辑", notes="采购-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinancePurchase tfFinancePurchase) {
		tfFinancePurchaseService.updateById(tfFinancePurchase);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "采购-通过id删除")
	@ApiOperation(value="采购-通过id删除", notes="采购-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFinancePurchaseService.removeById(id);
		return Result.ok("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "采购-批量删除")
	@ApiOperation(value="采购-批量删除", notes="采购-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfFinancePurchaseService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "采购-通过id查询")
	@ApiOperation(value="采购-通过id查询", notes="采购-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinancePurchase tfFinancePurchase = tfFinancePurchaseService.getById(id);
		if(tfFinancePurchase==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinancePurchase);
	}





    /**
    * 导出excel
    *
    * @param request
    * @param tfFinancePurchase
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinancePurchase tfFinancePurchase) {
        return super.exportXls(request, tfFinancePurchase, TfFinancePurchase.class, "采购");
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
        return super.importExcel(request, response, TfFinancePurchase.class);
    }

}
