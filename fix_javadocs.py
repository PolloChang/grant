import re

files_to_fix = {
    'src/main/java/com/grant/financial/repository/AccountRecordRepository.java': [
        ('執行 calculateStatistics 操作。', '@return 傳回 com.grant.financial.dto.StatisticsResponse 結果')
    ],
    'src/main/java/com/grant/financial/service/ExcelProcessingService.java': [
        ('執行 exportExcel 操作。', '@return 傳回 byte[] 結果')
    ],
    'src/main/java/com/grant/financial/service/TransactionService.java': [
        ('執行 getStatistics 操作。', '@return 傳回 com.grant.financial.dto.StatisticsResponse 結果')
    ]
}

for filepath, fixes in files_to_fix.items():
    with open(filepath, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    for fix_target, fix_add in fixes:
        for i, line in enumerate(lines):
            if fix_target in line:
                # Find the end of javadoc
                j = i
                while j < len(lines):
                    if '*/' in lines[j]:
                        break
                    j += 1

                # Insert before */
                indent = lines[j].split('*')[0]
                lines.insert(j, f"{indent}* {fix_add}\n")
                break

    with open(filepath, 'w', encoding='utf-8') as f:
        f.writelines(lines)
