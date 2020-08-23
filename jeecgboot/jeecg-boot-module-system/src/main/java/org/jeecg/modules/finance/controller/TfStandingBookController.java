package org.jeecg.modules.finance.controller;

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
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.entity.TfFinanceCostobject;
import org.jeecg.modules.finance.entity.TfStandingBook;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfCostobjectService;
import org.jeecg.modules.finance.service.ITfFinanceCostobjectService;
import org.jeecg.modules.finance.service.ITfStandingBookService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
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
 * @Description: 合同台账
 * @Author: jeecg-boot
 * @Date:   2020-06-15
 * @Version: V1.0
 */
@Api(tags="合同台账")
@RestController
@RequestMapping("/finance/tfStandingBook")
@Slf4j
public class TfStandingBookController extends JeecgController<TfStandingBook, ITfStandingBookService> {
	@Autowired
	private ITfStandingBookService tfStandingBookService;
	 @Autowired
	 private ITfCostobjectService tfCostobjectService;
	 @Autowired
	 private ITfFinanceCostobjectService tfFinanceCostobjectService;
	 @Autowired
	 private IFinanceService financeService;
	/**
	 * 分页列表查询
	 *
	 * @param tfStandingBook
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "合同台账-分页列表查询")
	@ApiOperation(value="合同台账-分页列表查询", notes="合同台账-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfStandingBookList")
	public Result<?> queryPageList(TfStandingBook tfStandingBook,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfStandingBook> queryWrapper = QueryGenerator.initQueryWrapper(tfStandingBook, req.getParameterMap());
		queryWrapper.orderByDesc("tfsb_ctype");
		queryWrapper.orderByDesc("tfsb_cnum");
		Page<TfStandingBook> page = new Page<TfStandingBook>(pageNo, pageSize);
		IPage<TfStandingBook> pageList = tfStandingBookService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfStandingBook
	 * @return
	 */
	@AutoLog(value = "合同台账-添加")
	@ApiOperation(value="合同台账-添加", notes="合同台账-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfStandingBook tfStandingBook) {
		tfStandingBookService.save(tfStandingBook);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfStandingBook
	 * @return
	 */
	@AutoLog(value = "合同台账-编辑")
	@ApiOperation(value="合同台账-编辑", notes="合同台账-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfStandingBook tfStandingBook) {
		tfStandingBookService.updateById(tfStandingBook);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同台账-通过id删除")
	@ApiOperation(value="合同台账-通过id删除", notes="合同台账-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		tfStandingBookService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "合同台账-批量删除")
	@ApiOperation(value="合同台账-批量删除", notes="合同台账-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tfStandingBookService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同台账-通过id查询")
	@ApiOperation(value="合同台账-通过id查询", notes="合同台账-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfStandingBook tfStandingBook = tfStandingBookService.getById(id);
		if(tfStandingBook==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfStandingBook);
	}

	 /**
	  * 获取合同台账的子表数据
	  */
	 @AutoLog(value = "合同台账-子表数据")
	 @ApiOperation(value="合同台账-子表数据", notes="合同台账-子表数据")
	 @GetMapping(value = "/queryChildData")
	 public Result<?> queryChildData(@RequestParam(name="id",required=true) String id) {
	 	List<TfFinanceCostobject> costlist = tfFinanceCostobjectService.list();
	 	Map<String,String> map = new HashMap<>();
		for (TfFinanceCostobject cost: costlist) {
			map.put(cost.getId(),cost.getTffcConstname());
		}
		Map<String,String> codemap = financeService.getDictByCode(Constants.BSNCODE);
	 	 List<TfCostobject> list = tfStandingBookService.queryChildData(id);
		 for (TfCostobject obj: list) {
		 	String name = obj.getTfcoName();
		 	String val = map.get(name);
		 	if(StringUtil.isEmpty(val)){
		 		val = name;
			}
			obj.setTfcoName(val);
		 	if(StringUtil.isNotEmpty(obj.getTfcoInfotype())){
				obj.setTfcoInfotype(codemap.get(obj.getTfcoInfotype()));
			}
		 }
		 if(list==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.ok(list);
	 }


    /**
    * 导出excel
    *
    * @param request
    * @param tfStandingBook
    */
    @RequestMapping(value = "/exportXls")
    @PermissionData(pageComponent = "finance/TfStandingBookList")
    public ModelAndView exportXls(HttpServletRequest request, TfStandingBook tfStandingBook) {
        return super.exportXls(request, tfStandingBook, TfStandingBook.class, "合同台账");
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
        return super.importExcel(request, response, TfStandingBook.class);
    }

}
