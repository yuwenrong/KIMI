// 全局配置
const API_BASE_URL = '/api';

// 工具函数
function formatDate(dateString) {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleString('zh-CN', {
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function showMessage(message, type = 'success') {
    const div = document.createElement('div');
    div.className = `alert alert-${type}`;
    div.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        padding: 15px 20px;
        border-radius: 8px;
        background: ${type === 'success' ? '#51cf66' : '#ff6b6b'};
        color: white;
        z-index: 9999;
        animation: slideIn 0.3s ease;
    `;
    div.textContent = message;
    document.body.appendChild(div);
    
    setTimeout(() => {
        div.remove();
    }, 3000);
}

// ==================== 活动管理页面 ====================

// 添加规则
function addRule() {
    const container = document.getElementById('rulesContainer');
    const ruleItem = document.createElement('div');
    ruleItem.className = 'rule-item';
    ruleItem.innerHTML = `
        <input type="text" placeholder="规则名称" class="rule-name">
        <select class="rule-type">
            <option value="TIME">时间规则</option>
            <option value="AMOUNT">金额规则</option>
            <option value="USER_TYPE">用户类型规则</option>
            <option value="CHANNEL">渠道规则</option>
        </select>
        <textarea class="rule-config" rows="2" placeholder="规则配置(JSON格式)"></textarea>
        <button type="button" class="btn-small btn-danger" onclick="removeRule(this)">删除</button>
    `;
    container.appendChild(ruleItem);
}

// 删除规则
function removeRule(btn) {
    btn.closest('.rule-item').remove();
}

// 重置表单
function resetForm() {
    document.getElementById('campaignForm').reset();
    document.getElementById('rulesContainer').innerHTML = `
        <div class="rule-item">
            <input type="text" placeholder="规则名称" class="rule-name" value="时间规则">
            <select class="rule-type">
                <option value="TIME">时间规则</option>
                <option value="AMOUNT">金额规则</option>
                <option value="USER_TYPE">用户类型规则</option>
                <option value="CHANNEL">渠道规则</option>
            </select>
            <textarea class="rule-config" rows="2" placeholder="规则配置(JSON格式)">{\n  "startTime": "09:00",\n  "endTime": "22:00"\n}</textarea>
            <button type="button" class="btn-small btn-danger" onclick="removeRule(this)">删除</button>
        </div>
    `;
}

// 提交活动表单
document.addEventListener('DOMContentLoaded', function() {
    const campaignForm = document.getElementById('campaignForm');
    if (campaignForm) {
        campaignForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            
            const formData = new FormData(campaignForm);
            const data = {
                name: formData.get('name'),
                description: formData.get('description'),
                type: formData.get('type'),
                status: 'DRAFT',
                startTime: formData.get('startTime').replace('T', ' ') + ':00',
                endTime: formData.get('endTime').replace('T', ' ') + ':00',
                participationLimit: parseInt(formData.get('participationLimit')) || 0,
                totalStock: parseInt(formData.get('totalStock')) || -1,
                rules: []
            };
            
            // 收集规则
            document.querySelectorAll('.rule-item').forEach(item => {
                const name = item.querySelector('.rule-name').value;
                const type = item.querySelector('.rule-type').value;
                const config = item.querySelector('.rule-config').value;
                
                if (name && config) {
                    try {
                        JSON.parse(config); // 验证JSON
                        data.rules.push({
                            name: name,
                            type: type,
                            config: config,
                            priority: 0,
                            enabled: true
                        });
                    } catch (e) {
                        showMessage('规则配置JSON格式错误: ' + name, 'error');
                        return;
                    }
                }
            });
            
            try {
                const response = await fetch(`${API_BASE_URL}/campaigns`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(data)
                });
                
                const result = await response.json();
                if (result.code === 200) {
                    showMessage('活动创建成功！');
                    setTimeout(() => location.reload(), 1000);
                } else {
                    showMessage(result.message || '创建失败', 'error');
                }
            } catch (error) {
                showMessage('网络错误: ' + error.message, 'error');
            }
        });
    }
});

// 更新活动状态
async function updateStatus(id, status) {
    try {
        const response = await fetch(`${API_BASE_URL}/campaigns/${id}/status?status=${status}`, {
            method: 'PUT'
        });
        
        const result = await response.json();
        if (result.code === 200) {
            showMessage('状态更新成功！');
            setTimeout(() => location.reload(), 500);
        } else {
            showMessage(result.message || '更新失败', 'error');
        }
    } catch (error) {
        showMessage('网络错误: ' + error.message, 'error');
    }
}

// 删除活动
async function deleteCampaign(id) {
    if (!confirm('确定要删除这个活动吗？')) return;
    
    try {
        const response = await fetch(`${API_BASE_URL}/campaigns/${id}`, {
            method: 'DELETE'
        });
        
        const result = await response.json();
        if (result.code === 200) {
            showMessage('删除成功！');
            setTimeout(() => location.reload(), 500);
        } else {
            showMessage(result.message || '删除失败', 'error');
        }
    } catch (error) {
        showMessage('网络错误: ' + error.message, 'error');
    }
}

// ==================== 参与活动页面 ====================

// 选择活动
function selectCampaign(element) {
    document.querySelectorAll('.campaign-option').forEach(opt => opt.classList.remove('selected'));
    element.classList.add('selected');
    document.getElementById('campaignId').value = element.dataset.id;
}

// 选择用户
function selectUser(element) {
    document.querySelectorAll('.user-option').forEach(opt => opt.classList.remove('selected'));
    element.classList.add('selected');
    document.getElementById('userId').value = element.dataset.id;
}

// 提交参与表单
document.addEventListener('DOMContentLoaded', function() {
    const participateForm = document.getElementById('participateForm');
    if (participateForm) {
        participateForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            
            const campaignId = document.getElementById('campaignId').value;
            const userId = document.getElementById('userId').value;
            
            if (!campaignId) {
                showMessage('请先选择活动', 'error');
                return;
            }
            if (!userId) {
                showMessage('请先选择用户', 'error');
                return;
            }
            
            const data = {
                campaignId: parseInt(campaignId),
                userId: parseInt(userId),
                orderAmount: parseFloat(document.getElementById('orderAmount').value),
                channel: document.getElementById('channel').value,
                productCategory: document.getElementById('productCategory').value
            };
            
            const resultArea = document.getElementById('resultArea');
            const resultContent = document.getElementById('resultContent');
            
            try {
                resultArea.style.display = 'block';
                resultArea.className = 'result-area';
                resultContent.innerHTML = '<p>处理中...</p>';
                
                const response = await fetch(`${API_BASE_URL}/participations`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(data)
                });
                
                const result = await response.json();
                
                if (result.code === 200) {
                    resultArea.classList.add('success');
                    resultContent.innerHTML = `
                        <h3>🎉 参与成功！</h3>
                        <p>${result.message}</p>
                        <div class="reward-info">
                            <p><strong>优惠金额:</strong> ¥${result.data.discountAmount || 0}</p>
                            <p><strong>实付金额:</strong> ¥${result.data.finalAmount || result.data.orderAmount}</p>
                            <p><strong>奖励详情:</strong></p>
                            <pre>${JSON.stringify(result.data.reward, null, 2)}</pre>
                        </div>
                    `;
                } else {
                    resultArea.classList.add('error');
                    resultContent.innerHTML = `
                        <h3>😔 参与失败</h3>
                        <p>${result.message}</p>
                    `;
                }
            } catch (error) {
                resultArea.classList.add('error');
                resultContent.innerHTML = `<p>网络错误: ${error.message}</p>`;
            }
        });
    }
});

// 加载参与历史
async function loadParticipationHistory() {
    const userId = document.getElementById('historyUserId').value;
    const historyArea = document.getElementById('historyArea');
    
    if (!userId) {
        historyArea.innerHTML = '';
        return;
    }
    
    try {
        historyArea.innerHTML = '<p>加载中...</p>';
        
        const response = await fetch(`${API_BASE_URL}/participations/user/${userId}`);
        const result = await response.json();
        
        if (result.code === 200 && result.data.length > 0) {
            let html = '<table class="table"><thead><tr>' +
                '<th>活动</th><th>状态</th><th>订单金额</th><th>优惠</th><th>时间</th>' +
                '</tr></thead><tbody>';
            
            result.data.forEach(item => {
                html += `<tr>
                    <td>${item.campaign?.name || '-'}</td>
                    <td><span class="status ${item.status}">${item.status}</span></td>
                    <td>¥${item.orderAmount || 0}</td>
                    <td>¥${item.discountAmount || 0}</td>
                    <td>${formatDate(item.createdAt)}</td>
                </tr>`;
            });
            
            html += '</tbody></table>';
            historyArea.innerHTML = html;
        } else {
            historyArea.innerHTML = '<div class="empty">暂无参与记录</div>';
        }
    } catch (error) {
        historyArea.innerHTML = `<p class="error">加载失败: ${error.message}</p>`;
    }
}

// 添加CSS动画
const style = document.createElement('style');
style.textContent = `
    @keyframes slideIn {
        from { transform: translateX(100%); opacity: 0; }
        to { transform: translateX(0); opacity: 1; }
    }
`;
document.head.appendChild(style);
