/* Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.jeecg.modules.finance.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import org.jeecg.modules.finance.entity.TfTravelAllowance;
import org.jeecg.modules.finance.entity.TfTravelCityfee;
import org.jeecg.modules.finance.entity.TfTravelOther;
import org.jeecg.modules.finance.entity.TfTravelStay;
import org.jeecg.modules.finance.entity.TfTravelTraffic;
import org.jeecg.modules.finance.entity.TfTravelTrip;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@ApiModel(value="审批日志", description="工作流接口")
public class CommentEntityPage{


    /**主键*/
    @ApiModelProperty(value = "主键")
    protected String id_;
    @ApiModelProperty(value = "类型")
    protected String type_;
    @ApiModelProperty(value = "时间")
    protected Date time_;
    @ApiModelProperty(value = "用户手机号")
    protected String userId_;
    @ApiModelProperty(value = "任务id")
    protected String taskId_;
    @ApiModelProperty(value = "流程id")
    protected String processInstanceId_;
    @ApiModelProperty(value = "操作")
    protected String action_;
    @ApiModelProperty(value = "日志类型")
    protected String message_;
    @ApiModelProperty(value = "日志内容")
    protected String fullMessage_;
}
