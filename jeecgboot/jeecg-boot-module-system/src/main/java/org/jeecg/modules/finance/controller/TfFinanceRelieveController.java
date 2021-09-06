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
import org.jeecg.modules.finance.entity.TfApply;
import org.jeecg.modules.finance.entity.TfContract;
import org.jeecg.modules.finance.entity.TfFinanceRelieve;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfApplyService;
import org.jeecg.modules.finance.service.ITfContractService;
import org.jeecg.modules.finance.service.ITfFinanceRelieveService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.position.service.IFlowPositionUserService;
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

 /**
 * @Description: 合同解除协议
 * @Author: jeecg-boot
 * @Date:   2020-12-13
 * @Version: V1.0
 */
@Api(tags="合同解除协议")
@RestController
@RequestMapping("/finance/tfFinanceRelieve")
@Slf4j
public class TfFinanceRelieveController extends JeecgController<TfFinanceRelieve, ITfFinanceRelieveService> {
	@Autowired
	private ITfFinanceRelieveService tfFinanceRelieveService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private ITfApplyService tfApplyService;
	 @Autowired
	 private ITfContractService tfContractService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceRelieve
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "合同解除协议-分页列表查询")
	@ApiOperation(value="合同解除协议-分页列表查询", notes="合同解除协议-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TfFinanceRelieve tfFinanceRelieve,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinanceRelieve> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceRelieve, req.getParameterMap());
		Page<TfFinanceRelieve> page = new Page<TfFinanceRelieve>(pageNo, pageSize);
		IPage<TfFinanceRelieve> pageList = tfFinanceRelieveService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinanceRelieve
	 * @return
	 */
	@AutoLog(value = "合同解除协议-添加")
	@ApiOperation(value="合同解除协议-添加", notes="合同解除协议-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceRelieve tfFinanceRelieve) {
		addParams(tfFinanceRelieve);
		tfFinanceRelieveService.save(tfFinanceRelieve);
		return Result.ok("添加成功！");
	}



	 /**
	 *  编辑
	 *
	 * @param tfFinanceRelieve
	 * @return
	 */
	@AutoLog(value = "合同解除协议-编辑")
	@ApiOperation(value="合同解除协议-编辑", notes="合同解除协议-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceRelieve tfFinanceRelieve) {
		addParams(tfFinanceRelieve);
		tfFinanceRelieveService.updateById(tfFinanceRelieve);
		return Result.ok("编辑成功!");
	}

	 /**
	  * 添加合同参数
	  * @param lf
	  */
	 private void addParams(TfFinanceRelieve lf) {
	 	QueryWrapper<TfFinanceRelieve> wapper = new QueryWrapper();
		wapper.eq("tffc_contractnum",lf.getTffcContractnum());
		wapper.apply("(flowstatus = '0' or flowstatus = '1' or flowstatus = '2')");
//		wapper.eq("flowstatus", Constants.FLOWABLE_DRAFT);
//		wapper.or();
//		wapper.eq("flowstatus", Constants.FLOWABLE_RUNNING);
//		wapper.or();
//		wapper.eq("flowstatus",Constants.FLOWABLE_PASS);
		TfFinanceRelieve relieve = tfFinanceRelieveService.getOne(wapper);
		if (relieve != null){
			throw new RuntimeException("该合同已经存在解除协议!");
		}

		TfContract contract =  financeService.getContractByNum(lf.getTffcContractnum());
		lf.setFlowkey(contract.getFlowkey());
		lf.setBsncode(Constants.CONTRACT_RELIEVE);

		lf.setTffcCompany(contract.getTfcCompany());
		lf.setFlowstatus(Constants.FLOWABLE_DRAFT);
		lf.setInfotypeflowid(contract.getFlowid());
		lf.setInfotypeid(contract.getId());
	 }
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同解除协议-通过id删除")
	@ApiOperation(value="合同解除协议-通过id删除", notes="合同解除协议-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFinanceRelieveService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "合同解除协议-批量删除")
	@ApiOperation(value="合同解除协议-批量删除", notes="合同解除协议-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfFinanceRelieveService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同解除协议-通过id查询")
	@ApiOperation(value="合同解除协议-通过id查询", notes="合同解除协议-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceRelieve tfFinanceRelieve = tfFinanceRelieveService.getById(id);
		if(tfFinanceRelieve==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceRelieve);
	}

	 public void getApplyMapAfter(HttpServletRequest req, net.sf.json.JSONObject data, String id, String entity) {
		 String flowid = (String) data.get("flowid");
		 String status = (String) data.get("status");
		 TfFinanceRelieve lf = tfFinanceRelieveService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfFinanceRelieveService.saveOrUpdate(lf);
	 }
	 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String id = req.getParameter("id");
		 TfFinanceRelieve lf = tfFinanceRelieveService.getById(id);
		 TfContract contract = financeService.getContractByNum(lf.getTffcContractnum());
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(contract.getTfcCompany());
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 map.put("headline", contract.getTfcContractname() + "解除协议");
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
		 TfFinanceRelieve relieve = tfFinanceRelieveService.getById(lf.getId());
		 relieve.setFlowstatus(lf.getFlowstatus());
		 tfFinanceRelieveService.save(relieve);
		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			TfContract contract = financeService.getContractByNum(relieve.getTffcContractnum());
			contract.setFlowstatus(Constants.FLOWABLE_END);
		 	TfApply apply = financeService.getApplyByNum(contract.getTfcApplynum());
		 	if(apply != null){
		 		apply.setFlowstatus(Constants.FLOWABLE_END);
			}

		 	tfContractService.updateById(contract);
			tfApplyService.updateById(apply);
		 }
		 return Result.ok("编辑成功!");
	 }
    /**
    * 导出excel
    *
    * @param request
    * @param tfFinanceRelieve
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinanceRelieve tfFinanceRelieve) {
        return super.exportXls(request, tfFinanceRelieve, TfFinanceRelieve.class, "合同解除协议");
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
        return super.importExcel(request, response, TfFinanceRelieve.class);
    }

}
