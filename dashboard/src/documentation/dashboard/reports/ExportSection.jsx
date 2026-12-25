import { Alert, Typography } from 'antd';
import { DownloadOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const ExportSection = () => (
  <SectionCard
    icon={<DownloadOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Export Behavior"
    id="export-behavior"
  >
    <Paragraph>
      The export button creates a CSV in the browser from the current analytics response. It respects the active column
      order so the downloaded file matches the structure the operator has prepared in the UI.
    </Paragraph>

    <Alert
      showIcon
      type="info"
      message="When export is the better option"
      description={
        <span>
          Use export when the table warns that only the first <IC>500</IC> rows are shown, or when you need to preserve
          the exact field order for external analysis or handoff.
        </span>
      }
    />
  </SectionCard>
);

export default ExportSection;
