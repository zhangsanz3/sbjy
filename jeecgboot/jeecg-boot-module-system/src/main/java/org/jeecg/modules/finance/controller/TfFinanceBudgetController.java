package org.jeecg.modules.finance.controller;

import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lombok.val;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jeecg.modules.finance.entity.TfFinanceSubject;
import org.jeecg.modules.system.util.Constants;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.vo.LoginUser;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.TfFinanceDetail;
import org.jeecg.modules.finance.entity.TfFinanceBudget;
import org.jeecg.modules.finance.vo.TfFinanceBudgetPage;
import org.jeecg.modules.finance.service.ITfFinanceBudgetService;
import org.jeecg.modules.finance.service.ITfFinanceDetailService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;

 /**
 * @Description: 预算主表
 * @Author: jeecg-boot
 * @Date:   2020-05-26
 * @Version: V1.0
 */
@Api(tags="预算主表")
@RestController
@RequestMapping("/finance/tfFinanceBudget")
@Slf4j
public class TfFinanceBudgetController {
	@Autowired
	private ITfFinanceBudgetService tfFinanceBudgetService;
	@Autowired
	private ITfFinanceDetailService tfFinanceDetailService;
	
	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceBudget
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "预算主表-分页列表查询")
	@ApiOperation(value="预算主表-分页列表查询", notes="预算主表-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFinanceBudgetList")
	public Result<?> queryPageList(TfFinanceBudget tfFinanceBudget,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinanceBudget> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceBudget, req.getParameterMap());
		Page<TfFinanceBudget> page = new Page<TfFinanceBudget>(pageNo, pageSize);
		IPage<TfFinanceBudget> pageList = tfFinanceBudgetService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinanceBudgetPage
	 * @return
	 */
	@AutoLog(value = "预算主表-添加")
	@ApiOperation(value="预算主表-添加", notes="预算主表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceBudgetPage tfFinanceBudgetPage) {
		TfFinanceBudget tfFinanceBudget = new TfFinanceBudget();
		BeanUtils.copyProperties(tfFinanceBudgetPage, tfFinanceBudget);
		tfFinanceBudgetService.saveMain(tfFinanceBudget, tfFinanceBudgetPage.getTfFinanceDetailList());
		return Result.ok("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param tfFinanceBudgetPage
	 * @return
	 */
	@AutoLog(value = "预算主表-编辑")
	@ApiOperation(value="预算主表-编辑", notes="预算主表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceBudgetPage tfFinanceBudgetPage) {
		TfFinanceBudget tfFinanceBudget = new TfFinanceBudget();
		BeanUtils.copyProperties(tfFinanceBudgetPage, tfFinanceBudget);
		TfFinanceBudget tfFinanceBudgetEntity = tfFinanceBudgetService.getById(tfFinanceBudget.getId());
		if(tfFinanceBudgetEntity==null) {
			return Result.error("未找到对应数据");
		}
		tfFinanceBudgetService.updateMain(tfFinanceBudget, tfFinanceBudgetPage.getTfFinanceDetailList());
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预算主表-通过id删除")
	@ApiOperation(value="预算主表-通过id删除", notes="预算主表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFinanceBudgetService.delMain(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "预算主表-批量删除")
	@ApiOperation(value="预算主表-批量删除", notes="预算主表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfFinanceBudgetService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功！");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预算主表-通过id查询")
	@ApiOperation(value="预算主表-通过id查询", notes="预算主表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceBudget tfFinanceBudget = tfFinanceBudgetService.getById(id);
		if(tfFinanceBudget==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceBudget);

	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预算明细通过主表ID查询")
	@ApiOperation(value="预算明细主表ID查询", notes="预算明细-通主表ID查询")
	@GetMapping(value = "/queryTfFinanceDetailByMainId")
	public Result<?> queryTfFinanceDetailListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfFinanceDetail> tfFinanceDetailList = tfFinanceDetailService.selectByMainId(id);
		return Result.ok(tfFinanceDetailList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfFinanceBudget
    */
    @RequestMapping(value = "/exportXls")
    @PermissionData(pageComponent = "finance/TfFinanceBudgetList")
    public ModelAndView exportXls(HttpServletRequest request, TfFinanceBudget tfFinanceBudget) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<TfFinanceBudget> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceBudget, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<TfFinanceBudget> queryList = tfFinanceBudgetService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<TfFinanceBudget> tfFinanceBudgetList = new ArrayList<TfFinanceBudget>();
      if(oConvertUtils.isEmpty(selections)) {
          tfFinanceBudgetList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          tfFinanceBudgetList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<TfFinanceBudgetPage> pageList = new ArrayList<TfFinanceBudgetPage>();
      for (TfFinanceBudget main : tfFinanceBudgetList) {
          TfFinanceBudgetPage vo = new TfFinanceBudgetPage();
          BeanUtils.copyProperties(main, vo);
          List<TfFinanceDetail> tfFinanceDetailList = tfFinanceDetailService.selectByMainId(main.getId());
          vo.setTfFinanceDetailList(tfFinanceDetailList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "预算主表列表");
      mv.addObject(NormalExcelConstants.CLASS, TfFinanceBudgetPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("预算主表数据", "导出人:"+sysUser.getRealname(), "预算主表"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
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
      MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
      Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
      for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
          MultipartFile file = entity.getValue();// 获取上传文件对象
          ImportParams params = new ImportParams();
          params.setTitleRows(2);
          params.setHeadRows(1);
          params.setNeedSave(true);
          try {
              List<TfFinanceBudgetPage> list = ExcelImportUtil.importExcel(file.getInputStream(), TfFinanceBudgetPage.class, params);
              for (TfFinanceBudgetPage page : list) {
                  TfFinanceBudget po = new TfFinanceBudget();
                  BeanUtils.copyProperties(page, po);
                  tfFinanceBudgetService.saveMain(po, page.getTfFinanceDetailList());
              }
              return Result.ok("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("文件导入失败:"+e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.ok("文件导入失败！");
    }




 }
