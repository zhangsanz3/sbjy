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
import org.jeecg.modules.finance.entity.TfContractSingleprice;
import org.jeecg.modules.finance.service.ITfContractSinglepriceService;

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

 /**
 * @Description: 单价合同产值
 * @Author: jeecg-boot
 * @Date:   2020-12-17
 * @Version: V1.0
 */
@Api(tags="单价合同产值")
@RestController
@RequestMapping("/finance/tfContractSingleprice")
@Slf4j
public class TfContractSinglepriceController extends JeecgController<TfContractSingleprice, ITfContractSinglepriceService> {
	@Autowired
	private ITfContractSinglepriceService tfContractSinglepriceService;
	
	/**
	 * 分页列表查询
	 *
	 * @param tfContractSingleprice
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "单价合同产值-分页列表查询")
	@ApiOperation(value="单价合同产值-分页列表查询", notes="单价合同产值-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TfContractSingleprice tfContractSingleprice,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfContractSingleprice> queryWrapper = QueryGenerator.initQueryWrapper(tfContractSingleprice, req.getParameterMap());
		Page<TfContractSingleprice> page = new Page<TfContractSingleprice>(pageNo, pageSize);
		IPage<TfContractSingleprice> pageList = tfContractSinglepriceService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfContractSingleprice
	 * @return
	 */
	@AutoLog(value = "单价合同产值-添加")
	@ApiOperation(value="单价合同产值-添加", notes="单价合同产值-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfContractSingleprice tfContractSingleprice) {
		tfContractSinglepriceService.save(tfContractSingleprice);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfContractSingleprice
	 * @return
	 */
	@AutoLog(value = "单价合同产值-编辑")
	@ApiOperation(value="单价合同产值-编辑", notes="单价合同产值-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfContractSingleprice tfContractSingleprice) {
		tfContractSinglepriceService.updateById(tfContractSingleprice);
		return Result.ok("编辑成功!");
	}

	 /**
	  * 添加值
	  */
	private void addContract(TfContractSingleprice lf){
		//合同登记
		//合同审批

	}

	private void addbook(TfContractSingleprice lf){
		//记录合同台账

	}
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "单价合同产值-通过id删除")
	@ApiOperation(value="单价合同产值-通过id删除", notes="单价合同产值-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfContractSinglepriceService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "单价合同产值-批量删除")
	@ApiOperation(value="单价合同产值-批量删除", notes="单价合同产值-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfContractSinglepriceService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "单价合同产值-通过id查询")
	@ApiOperation(value="单价合同产值-通过id查询", notes="单价合同产值-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfContractSingleprice tfContractSingleprice = tfContractSinglepriceService.getById(id);
		if(tfContractSingleprice==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfContractSingleprice);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfContractSingleprice
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfContractSingleprice tfContractSingleprice) {
        return super.exportXls(request, tfContractSingleprice, TfContractSingleprice.class, "单价合同产值");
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
        return super.importExcel(request, response, TfContractSingleprice.class);
    }

}
