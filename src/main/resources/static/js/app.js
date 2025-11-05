// 图片水印应用 JavaScript
document.addEventListener('DOMContentLoaded', function() {
    // DOM 元素
    const dropZone = document.getElementById('dropZone');
    const fileInput = document.getElementById('fileInput');
    const browseBtn = document.getElementById('browseBtn');
    const uploadProgress = document.getElementById('uploadProgress');
    const uploadStatus = document.getElementById('uploadStatus');
    const imagePreview = document.getElementById('imagePreview');
    const watermarkForm = document.getElementById('watermarkForm');
    const applyWatermarkBtn = document.getElementById('applyWatermarkBtn');
    const resetBtn = document.getElementById('resetBtn');
    const downloadBtn = document.getElementById('downloadBtn');
    const toast = new bootstrap.Toast(document.getElementById('toast'));
    const toastMessage = document.getElementById('toastMessage');
    
    // 水印设置元素
    const watermarkText = document.getElementById('watermarkText');
    const fontName = document.getElementById('fontName');
    const fontSize = document.getElementById('fontSize');
    const fontSizeValue = document.getElementById('fontSizeValue');
    const fontColor = document.getElementById('fontColor');
    const fontColorHex = document.getElementById('fontColorHex');
    const opacity = document.getElementById('opacity');
    const opacityValue = document.getElementById('opacityValue');
    const position = document.getElementById('position');
    
    // 状态变量
    let originalFileName = '';
    let currentFileName = '';
    let watermarkedFileName = '';
    
    // 初始化事件监听器
    initializeEventListeners();
    
    function initializeEventListeners() {
        // 文件上传相关事件
        browseBtn.addEventListener('click', (e) => {
            e.stopPropagation();
            fileInput.click();
        });
        fileInput.addEventListener('change', handleFileSelect);
        
        // 拖拽上传事件
        dropZone.addEventListener('dragover', handleDragOver);
        dropZone.addEventListener('dragleave', handleDragLeave);
        dropZone.addEventListener('drop', handleDrop);
        dropZone.addEventListener('click', (e) => {
            // 确保点击的不是浏览按钮
            if (e.target !== browseBtn && !browseBtn.contains(e.target)) {
                fileInput.click();
            }
        });
        
        // 水印设置事件
        fontSize.addEventListener('input', updateFontSizeValue);
        fontColor.addEventListener('input', updateFontColorHex);
        fontColorHex.addEventListener('input', updateFontColor);
        opacity.addEventListener('input', updateOpacityValue);
        
        // 按钮事件
        applyWatermarkBtn.addEventListener('click', applyWatermark);
        resetBtn.addEventListener('click', resetImage);
        downloadBtn.addEventListener('click', downloadImage);
    }
    
    // 处理文件选择
    function handleFileSelect(e) {
        const file = e.target.files[0];
        if (file) {
            uploadFile(file);
        }
    }
    
    // 处理拖拽悬停
    function handleDragOver(e) {
        e.preventDefault();
        e.stopPropagation();
        dropZone.classList.add('dragover');
    }
    
    // 处理拖拽离开
    function handleDragLeave(e) {
        e.preventDefault();
        e.stopPropagation();
        dropZone.classList.remove('dragover');
    }
    
    // 处理拖拽放下
    function handleDrop(e) {
        e.preventDefault();
        e.stopPropagation();
        dropZone.classList.remove('dragover');
        
        const files = e.dataTransfer.files;
        if (files.length > 0) {
            uploadFile(files[0]);
        }
    }
    
    // 上传文件
    function uploadFile(file) {
        // 验证文件类型
        if (!file.type.startsWith('image/')) {
            showToast('请选择图片文件！', 'danger');
            return;
        }
        
        // 验证文件大小 (10MB)
        if (file.size > 10 * 1024 * 1024) {
            showToast('文件大小不能超过 10MB！', 'danger');
            return;
        }
        
        const formData = new FormData();
        formData.append('file', file);
        
        // 显示上传进度
        uploadProgress.classList.remove('d-none');
        uploadStatus.innerHTML = '';
        updateProgressBar(0);
        
        // 发送上传请求
        fetch('/upload', {
            method: 'POST',
            body: formData
        })
        .then(response => response.json())
        .then(data => {
            uploadProgress.classList.add('d-none');
            
            if (data.success) {
                originalFileName = data.originalFileName;
                currentFileName = data.fileName;
                displayImage(currentFileName);
                applyWatermarkBtn.disabled = false;
                resetBtn.disabled = false;
                showToast('图片上传成功！', 'success');
            } else {
                showToast(data.message || '上传失败', 'danger');
            }
        })
        .catch(error => {
            uploadProgress.classList.add('d-none');
            showToast('上传过程中发生错误：' + error.message, 'danger');
            console.error('Upload error:', error);
        });
    }
    
    // 更新进度条
    function updateProgressBar(percent) {
        const progressBar = uploadProgress.querySelector('.progress-bar');
        progressBar.style.width = percent + '%';
        progressBar.setAttribute('aria-valuenow', percent);
    }
    
    // 显示图片
    function displayImage(fileName) {
        imagePreview.innerHTML = `<img src="/image/${fileName}" alt="预览图片" class="img-fluid">`;
    }
    
    // 更新字体大小值
    function updateFontSizeValue() {
        fontSizeValue.textContent = fontSize.value;
    }
    
    // 更新字体颜色十六进制值
    function updateFontColorHex() {
        fontColorHex.value = fontColor.value;
    }
    
    // 更新字体颜色
    function updateFontColor() {
        if (/^#[0-9A-F]{6}$/i.test(fontColorHex.value)) {
            fontColor.value = fontColorHex.value;
        }
    }
    
    // 更新透明度值
    function updateOpacityValue() {
        opacityValue.textContent = opacity.value + '%';
    }
    
    // 应用水印
    function applyWatermark() {
        if (!currentFileName) {
            showToast('请先上传图片！', 'warning');
            return;
        }
        
        // 禁用按钮并显示加载状态
        applyWatermarkBtn.disabled = true;
        applyWatermarkBtn.innerHTML = '<span class="loading me-2"></span>处理中...';
        
        // 获取水印设置
        const watermarkData = {
            text: watermarkText.value,
            fontName: fontName.value,
            fontSize: parseInt(fontSize.value),
            color: fontColor.value.replace('#', ''),
            opacity: parseInt(opacity.value) / 100,
            position: position.value
        };
        
        // 发送水印请求
        fetch(`/watermark?fileName=${currentFileName}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(watermarkData)
        })
        .then(response => response.json())
        .then(data => {
            // 恢复按钮状态
            applyWatermarkBtn.disabled = false;
            applyWatermarkBtn.innerHTML = '<i class="bi bi-brush me-2"></i>应用水印';
            
            if (data.success) {
                watermarkedFileName = data.watermarkedFileName;
                displayImage(watermarkedFileName);
                downloadBtn.disabled = false;
                showToast('水印应用成功！', 'success');
            } else {
                showToast(data.message || '水印应用失败', 'danger');
            }
        })
        .catch(error => {
            // 恢复按钮状态
            applyWatermarkBtn.disabled = false;
            applyWatermarkBtn.innerHTML = '<i class="bi bi-brush me-2"></i>应用水印';
            
            showToast('水印应用过程中发生错误：' + error.message, 'danger');
            console.error('Watermark error:', error);
        });
    }
    
    // 重置图片
    function resetImage() {
        if (currentFileName) {
            displayImage(currentFileName);
            watermarkedFileName = '';
            downloadBtn.disabled = true;
            showToast('已重置为原始图片', 'info');
        }
    }
    
    // 下载图片
    function downloadImage() {
        if (watermarkedFileName) {
            window.location.href = `/download/${watermarkedFileName}`;
        } else if (currentFileName) {
            window.location.href = `/download/${currentFileName}`;
        } else {
            showToast('没有可下载的图片', 'warning');
        }
    }
    
    // 显示提示消息
    function showToast(message, type = 'info') {
        toastMessage.textContent = message;
        
        // 更新 toast 样式
        const toastHeader = document.querySelector('.toast-header');
        const icon = toastHeader.querySelector('i');
        
        // 移除所有可能的颜色类
        icon.classList.remove('text-primary', 'text-success', 'text-danger', 'text-warning', 'text-info');
        
        // 添加对应的颜色类
        switch (type) {
            case 'success':
                icon.classList.add('text-success');
                break;
            case 'danger':
                icon.classList.add('text-danger');
                break;
            case 'warning':
                icon.classList.add('text-warning');
                break;
            default:
                icon.classList.add('text-info');
        }
        
        toast.show();
    }
});