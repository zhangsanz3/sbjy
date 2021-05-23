package org.jeecg.modules.finance.controller;

import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.modules.finance.entity.TfContract;
import org.jeecg.modules.finance.entity.TfFinanceRelieve;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfContractService;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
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
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.entity.TfFinanceContractless;
import org.jeecg.modules.finance.vo.TfFinanceContractlessPage;
import org.jeecg.modules.finance.service.ITfFinanceContractlessService;
import org.jeecg.modules.finance.service.ITfCostobjectService;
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

 /**
 * @Description: tf_finance_contractless
 * @Author: jeecg-boot
 * @Date:   2021-05-16
 * @Version: V1.0
 */
@Api(tags="tf_finance_contractless")
@RestController
@RequestMapping("/finance/tfFinanceContractless")
@Slf4j
public class TfFinanceContractlessController {
	@Autowired
	private ITfFinanceContractlessService tfFinanceContractlessService;
	@Autowired
	private ITfCostobjectService tfCostobjectService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	 @Autowired
	 private ITfContractService tfContractService;

	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceContractless
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "tf_finance_contractless-分页列表查询")
	@ApiOperation(value="tf_finance_contractless-分页列表查询", notes="tf_finance_contractless-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TfFinanceContractless tfFinanceContractless,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinanceContractless> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceContractless, req.getParameterMap());
		Page<TfFinanceContractless> page = new Page<TfFinanceContractless>(pageNo, pageSize);
		IPage<TfFinanceContractless> pageList = tfFinanceContractlessService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinanceContractlessPage
	 * @return
	 */
	@AutoLog(value = "tf_finance_contractless-添加")
	@ApiOperation(value="tf_finance_contractless-添加", notes="tf_finance_contractless-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceContractlessPage tfFinanceContractlessPage) {
		TfFinanceContractless tfFinanceContractless = new TfFinanceContractless();
		BeanUtils.copyProperties(tfFinanceContractlessPage, tfFinanceContractless);
		tfFinanceContractlessService.saveMain(tfFinanceContractless, tfFinanceContractlessPage.getTfCostobjectList());
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfFinanceContractlessPage
	 * @return
	 */
	@AutoLog(value = "tf_finance_contractless-编辑")
	@ApiOperation(value="tf_finance_contractless-编辑", notes="tf_finance_contractless-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceContractlessPage tfFinanceContractlessPage) {
		TfFinanceContractless tfFinanceContractless = new TfFinanceContractless();
		BeanUtils.copyProperties(tfFinanceContractlessPage, tfFinanceContractless);
		TfFinanceContractless tfFinanceContractlessEntity = tfFinanceContractlessService.getById(tfFinanceContractless.getId());
		if(tfFinanceContractlessEntity==null) {
			return Result.error("未找到对应数据");
		}
		tfFinanceContractlessService.updateMain(tfFinanceContractless, tfFinanceContractlessPage.getTfCostobjectList());
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "tf_finance_contractless-通过id删除")
	@ApiOperation(value="tf_finance_contractless-通过id删除", notes="tf_finance_contractless-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		tfFinanceContractlessService.delMain(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "tf_finance_contractless-批量删除")
	@ApiOperation(value="tf_finance_contractless-批量删除", notes="tf_finance_contractless-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tfFinanceContractlessService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功！");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "tf_finance_contractless-通过id查询")
	@ApiOperation(value="tf_finance_contractless-通过id查询", notes="tf_finance_contractless-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceContractless tfFinanceContractless = tfFinanceContractlessService.getById(id);
		if(tfFinanceContractless==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceContractless);
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同扣减的子表通过主表ID查询")
	@ApiOperation(value="合同扣减的子表主表ID查询", notes="合同扣减的子表-通主表ID查询")
	@GetMapping(value = "/queryTfCostobjectByMainId")
	public Result<?> queryTfCostobjectListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(id);
		return Result.ok(tfCostobjectList);
	}

	 public void getApplyMapAfter(HttpServletRequest req, net.sf.json.JSONObject data, String id, String entity) {
		 String flowid = (String) data.get("flowid");
		 String status = (String) data.get("status");
		 TfFinanceContractless lf = tfFinanceContractlessService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfFinanceContractlessService.saveOrUpdate(lf);
	 }
	 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String id = req.getParameter("id");
		 TfFinanceContractless lf = tfFinanceContractlessService.getById(id);
		 TfContract contract = financeService.getContractByNum(lf.getTffcContractnum());
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(contract.getTfcCompany());
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 map.put("headline", contract.getTfcContractname() + "合同扣减");
		 if (StringUtil.isNotEmpty(contract.getTfcAmount())) {
			 map.put("money",contract.getTfcAmount());
		 }else{
			 map.put("money",0);
		 }
		 map.put("projectname",contract.getTfcProjectname());//项目名称
		 map.put("company",contract.getTfcCompany());//公司名称
		 return map;
	 }


	 public Result<?> updatestatus(TfFinanceRelieve lf) {
		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_PASS)){

		 }
		 return Result.ok("编辑成功!");
	 }
    /**
    * 导出excel
    *
    * @param request
    * @param tfFinanceContractless
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinanceContractless tfFinanceContractless) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<TfFinanceContractless> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceContractless, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<TfFinanceContractless> queryList = tfFinanceContractlessService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<TfFinanceContractless> tfFinanceContractlessList = new ArrayList<TfFinanceContractless>();
      if(oConvertUtils.isEmpty(selections)) {
          tfFinanceContractlessList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          tfFinanceContractlessList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<TfFinanceContractlessPage> pageList = new ArrayList<TfFinanceContractlessPage>();
      for (TfFinanceContractless main : tfFinanceContractlessList) {
          TfFinanceContractlessPage vo = new TfFinanceContractlessPage();
          BeanUtils.copyProperties(main, vo);
          List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(main.getId());
          vo.setTfCostobjectList(tfCostobjectList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "tf_finance_contractless列表");
      mv.addObject(NormalExcelConstants.CLASS, TfFinanceContractlessPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("tf_finance_contractless数据", "导出人:"+sysUser.getRealname(), "tf_finance_contractless"));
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
              List<TfFinanceContractlessPage> list = ExcelImportUtil.importExcel(file.getInputStream(), TfFinanceContractlessPage.class, params);
              for (TfFinanceContractlessPage page : list) {
                  TfFinanceContractless po = new TfFinanceContractless();
                  BeanUtils.copyProperties(page, po);
                  tfFinanceContractlessService.saveMain(po, page.getTfCostobjectList());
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
