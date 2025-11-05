document.addEventListener('DOMContentLoaded', function() {
    const dropZone = document.getElementById('dropZone');
    const fileInput = document.getElementById('fileInput');
    const browseBtn = document.getElementById('browseBtn');
    const fileInfo = document.getElementById('fileInfo');
    const fileName = document.getElementById('fileName');
    const imagePreview = document.getElementById('imagePreview');
    const watermarkForm = document.getElementById('watermarkForm');
    const applyWatermarkBtn = document.getElementById('applyWatermarkBtn');
    const resetBtn = document.getElementById('resetBtn');
    const downloadBtn = document.getElementById('downloadBtn');
    const opacitySlider = document.getElementById('opacity');
    const opacityValue = document.getElementById('opacityValue');
    const watermarkType = document.getElementById('watermarkType');
    const positionControl = document.getElementById('positionControl');
    const densityControl = document.getElementById('densityControl');
    const densitySlider = document.getElementById('density');
    const densityValue = document.getElementById('densityValue');
    
    let uploadedFileName = null;
    let watermarkedFileName = null;
    
    // 更新透明度显示
    opacitySlider.addEventListener('input', function() {
        opacityValue.textContent = this.value + '%';
    });
    
    // 更新密度显示
    densitySlider.addEventListener('input', function() {
        densityValue.textContent = this.value;
    });
    
    // 水印类型切换
    watermarkType.addEventListener('change', function() {
        if (this.value === 'full') {
            // 满图水印模式：隐藏位置选择，显示密度控制
            positionControl.classList.add('d-none');
            densityControl.classList.remove('d-none');
        } else {
            // 单个水印模式：显示位置选择，隐藏密度控制
            positionControl.classList.remove('d-none');
            densityControl.classList.add('d-none');
        }
    });
    
    // 浏览按钮点击事件
    browseBtn.addEventListener('click', function() {
        fileInput.click();
    });
    
    // 文件选择事件
    fileInput.addEventListener('change', function() {
        if (this.files && this.files[0]) {
            handleFileUpload(this.files[0]);
        }
    });
    
    // 拖拽事件
    dropZone.addEventListener('dragover', function(e) {
        e.preventDefault();
        this.classList.add('bg-light');
    });
    
    dropZone.addEventListener('dragleave', function(e) {
        e.preventDefault();
        this.classList.remove('bg-light');
    });
    
    dropZone.addEventListener('drop', function(e) {
        e.preventDefault();
        this.classList.remove('bg-light');
        
        if (e.dataTransfer.files && e.dataTransfer.files[0]) {
            handleFileUpload(e.dataTransfer.files[0]);
        }
    });
    
    // 处理文件上传
    function handleFileUpload(file) {
        const formData = new FormData();
        formData.append('file', file);
        
        fetch('/tools/watermark/api/watermark/upload', {
            method: 'POST',
            body: formData
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                uploadedFileName = data.fileName;
                fileName.textContent = data.originalFileName;
                fileInfo.classList.remove('d-none');
                applyWatermarkBtn.disabled = false;
                
                // 显示图片预览
                displayImage('/tools/watermark/api/watermark/image/' + uploadedFileName);
            } else {
                alert('上传失败: ' + data.message);
            }
        })
        .catch(error => {
            console.error('Error:', error);
            alert('上传失败: ' + (error.message || '未知错误'));
        });
    }
    
    // 显示图片
    function displayImage(imageUrl) {
        // 添加时间戳防止浏览器缓存
        const timestamp = new Date().getTime();
        const separator = imageUrl.includes('?') ? '&' : '?';
        imagePreview.innerHTML = `<img src="${imageUrl}${separator}t=${timestamp}" class="img-fluid" alt="预览图片">`;
    }
    
    // 应用水印表单提交
    watermarkForm.addEventListener('submit', function(e) {
        e.preventDefault();
        
        if (!uploadedFileName) {
            alert('请先上传图片');
            return;
        }
        
        applyWatermarkBtn.disabled = true;
        applyWatermarkBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> 处理中...';
        
        const selectedWatermarkType = document.getElementById('watermarkType').value;
        
        const watermarkData = {
            text: document.getElementById('watermarkText').value,
            fontSize: parseInt(document.getElementById('fontSize').value),
            fontName: document.getElementById('fontFamily').value,
            color: document.getElementById('color').value,
            opacity: parseInt(document.getElementById('opacity').value) / 100.0,
            watermarkType: selectedWatermarkType
        };
        
        // 根据水印类型添加相应的参数
        if (selectedWatermarkType === 'full') {
            watermarkData.density = parseInt(document.getElementById('density').value);
        } else {
            watermarkData.position = document.getElementById('position').value;
        }
        
        fetch('/tools/watermark/api/watermark?fileName=' + uploadedFileName, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(watermarkData)
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                watermarkedFileName = data.watermarkedFileName;
                displayImage('/tools/watermark/api/watermark/image/' + watermarkedFileName);
                resetBtn.disabled = false;
                downloadBtn.disabled = false;
            } else {
                alert('应用水印失败: ' + data.message);
            }
        })
        .catch(error => {
            console.error('Error:', error);
            alert('应用水印失败: ' + (error.message || '未知错误'));
        })
        .finally(() => {
            applyWatermarkBtn.disabled = false;
            applyWatermarkBtn.innerHTML = '<i class="bi bi-check-circle"></i> 应用水印';
        });
    });
    
    // 重置按钮
    resetBtn.addEventListener('click', function() {
        if (uploadedFileName) {
            displayImage('/tools/watermark/api/watermark/image/' + uploadedFileName);
            watermarkedFileName = null;
            resetBtn.disabled = true;
            downloadBtn.disabled = true;
        }
    });
    
    // 下载按钮
    downloadBtn.addEventListener('click', function() {
        if (watermarkedFileName) {
            window.location.href = '/tools/watermark/api/watermark/download/' + watermarkedFileName;
        }
    });
});