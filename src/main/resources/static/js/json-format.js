// JSON格式化工具JavaScript
document.addEventListener('DOMContentLoaded', function() {
    const jsonInput = document.getElementById('jsonInput');
    const jsonOutput = document.getElementById('jsonOutput');
    const formatBeautify = document.getElementById('formatBeautify');
    const formatMinify = document.getElementById('formatMinify');
    const sortKeys = document.getElementById('sortKeys');
    const indentSize = document.getElementById('indentSize');
    const formatJson = document.getElementById('formatJson');
    const clearAll = document.getElementById('clearAll');
    const copyResult = document.getElementById('copyResult');
    
    // 格式化JSON
    formatJson.addEventListener('click', function() {
        const input = jsonInput.value.trim();
        
        if (!input) {
            showError('请输入JSON数据');
            return;
        }
        
        try {
            const jsonObj = JSON.parse(input);
            
            // 如果需要排序键
            if (sortKeys.checked) {
                sortObjectKeys(jsonObj);
            }
            
            let formattedJson;
            
            if (formatBeautify.checked) {
                // 美化格式
                let indent;
                switch (indentSize.value) {
                    case '2':
                        indent = 2;
                        break;
                    case '4':
                        indent = 4;
                        break;
                    case '8':
                        indent = 8;
                        break;
                    case 'tab':
                        indent = '\t';
                        break;
                    default:
                        indent = 4;
                }
                
                formattedJson = JSON.stringify(jsonObj, null, indent);
            } else {
                // 压缩格式
                formattedJson = JSON.stringify(jsonObj);
            }
            
            jsonOutput.value = formattedJson;
            copyResult.disabled = false;
            
            // 显示成功信息
            showSuccess('JSON格式化成功');
        } catch (error) {
            showError('JSON格式错误: ' + error.message);
        }
    });
    
    // 清空所有内容
    clearAll.addEventListener('click', function() {
        jsonInput.value = '';
        jsonOutput.value = '';
        copyResult.disabled = true;
    });
    
    // 复制结果
    copyResult.addEventListener('click', function() {
        jsonOutput.select();
        document.execCommand('copy');
        showSuccess('已复制到剪贴板');
    });
    
    // 递归排序对象的键
    function sortObjectKeys(obj) {
        if (Array.isArray(obj)) {
            return obj.forEach(sortObjectKeys);
        } else if (obj !== null && typeof obj === 'object') {
            const sortedKeys = Object.keys(obj).sort();
            sortedKeys.forEach(key => {
                if (typeof obj[key] === 'object' && obj[key] !== null) {
                    sortObjectKeys(obj[key]);
                }
            });
            
            // 重新构建对象，按照排序后的键顺序
            const sortedObj = {};
            sortedKeys.forEach(key => {
                sortedObj[key] = obj[key];
            });
            
            // 清空原对象并添加排序后的属性
            Object.keys(obj).forEach(key => delete obj[key]);
            Object.keys(sortedObj).forEach(key => obj[key] = sortedObj[key]);
        }
    }
    
    // 显示成功信息
    function showSuccess(message) {
        const alertDiv = document.createElement('div');
        alertDiv.className = 'alert alert-success alert-dismissible fade show mt-3';
        alertDiv.innerHTML = `
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        `;
        
        insertAlert(alertDiv);
    }
    
    // 显示错误信息
    function showError(message) {
        const alertDiv = document.createElement('div');
        alertDiv.className = 'alert alert-danger alert-dismissible fade show mt-3';
        alertDiv.innerHTML = `
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        `;
        
        insertAlert(alertDiv);
    }
    
    // 插入提示信息
    function insertAlert(alertDiv) {
        const container = jsonOutput.parentElement;
        const existingAlert = container.querySelector('.alert');
        
        if (existingAlert) {
            existingAlert.remove();
        }
        
        container.appendChild(alertDiv);
        
        // 3秒后自动消失
        setTimeout(() => {
            if (alertDiv.parentNode) {
                alertDiv.remove();
            }
        }, 3000);
    }
});