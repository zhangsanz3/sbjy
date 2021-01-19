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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.finance.entity.TfContractpeoplemanager;
import org.jeecg.modules.finance.service.ITfContractpeoplemanagerService;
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
 * @Description: 合同员关系维护表
 * @Author: jeecg-boot
 * @Date:   2020-06-27
 * @Version: V1.0
 */
@Api(tags="合同员关系维护表")
@RestController
@RequestMapping("/finance/tfContractpeoplemanager")
@Slf4j
public class TfContractpeoplemanagerController extends JeecgController<TfContractpeoplemanager, ITfContractpeoplemanagerService> {
	@Autowired
	private ITfContractpeoplemanagerService tfContractpeoplemanagerService;
	
	/**
	 * 分页列表查询
	 *
	 * @param tfContractpeoplemanager
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "合同员关系维护表-分页列表查询")
	@ApiOperation(value="合同员关系维护表-分页列表查询", notes="合同员关系维护表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TfContractpeoplemanager tfContractpeoplemanager,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfContractpeoplemanager> queryWrapper = QueryGenerator.initQueryWrapper(tfContractpeoplemanager, req.getParameterMap());
		Page<TfContractpeoplemanager> page = new Page<TfContractpeoplemanager>(pageNo, pageSize);
		IPage<TfContractpeoplemanager> pageList = tfContractpeoplemanagerService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfContractpeoplemanager
	 * @return
	 */
	@AutoLog(value = "合同员关系维护表-添加")
	@ApiOperation(value="合同员关系维护表-添加", notes="合同员关系维护表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfContractpeoplemanager tfContractpeoplemanager) {
		tfContractpeoplemanagerService.save(tfContractpeoplemanager);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfContractpeoplemanager
	 * @return
	 */
	@AutoLog(value = "合同员关系维护表-编辑")
	@ApiOperation(value="合同员关系维护表-编辑", notes="合同员关系维护表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfContractpeoplemanager tfContractpeoplemanager) {
		tfContractpeoplemanagerService.updateById(tfContractpeoplemanager);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同员关系维护表-通过id删除")
	@ApiOperation(value="合同员关系维护表-通过id删除", notes="合同员关系维护表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfContractpeoplemanagerService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "合同员关系维护表-批量删除")
	@ApiOperation(value="合同员关系维护表-批量删除", notes="合同员关系维护表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfContractpeoplemanagerService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同员关系维护表-通过id查询")
	@ApiOperation(value="合同员关系维护表-通过id查询", notes="合同员关系维护表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfContractpeoplemanager tfContractpeoplemanager = tfContractpeoplemanagerService.getById(id);
		if(tfContractpeoplemanager==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfContractpeoplemanager);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfContractpeoplemanager
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfContractpeoplemanager tfContractpeoplemanager) {
        return super.exportXls(request, tfContractpeoplemanager, TfContractpeoplemanager.class, "合同员关系维护表");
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
        return super.importExcel(request, response, TfContractpeoplemanager.class);
    }

}
