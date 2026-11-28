import { Component, Input } from '@angular/core';
import { TranslocoPipe } from '@jsverse/transloco';
import { LucideDownload, LucideFileText } from '@lucide/angular';
import { Attachment } from '../../../models/attachment.model';

@Component({
  selector: 'app-attachments-card',
  imports: [
    TranslocoPipe,
    LucideDownload,
    LucideFileText,
  ],
  templateUrl: './attachments-info.html',
})
export class AttachmentsCardComponent {

  @Input() attachments: Attachment[] = [];
}
