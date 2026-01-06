import { Component, OnInit } from '@angular/core';
import { VendorService } from 'src/app/core/services/vendor.service';
import { AddressService } from 'src/app/core/services/address.service';

@Component({
  selector: 'app-admin-vendors',
  templateUrl: './admin-vendors.component.html'
})
export class AdminVendorsComponent implements OnInit {
  vendors: any[] = [];
  branches: any[] = [];
  loading = false;
  error = '';
  selectedVendor: any = null;
  showBranchesModal = false;

  constructor(private vendorService: VendorService, private addressService: AddressService) {}

  ngOnInit(): void {
    this.loading = true;
    this.vendorService.getAll().subscribe({
      next: (v) => {
        this.vendors = Array.isArray(v) ? v : [];
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load vendors';
        this.loading = false;
      }
    });
  }

  viewVendor(vendor: any): void {
    this.selectedVendor = vendor;
    this.showBranchesModal = true;
    this.loadBranches(vendor.id || vendor.vendorId);
  }

  loadBranches(vendorId: number): void {
    this.vendorService.getBranchesByVendor(vendorId).subscribe({
      next: (b) => {
        this.branches = Array.isArray(b) ? b : [];
        // Fetch address details for each branch
        this.branches.forEach(branch => {
          if (branch.addressId) {
            this.addressService.getAddressById(branch.addressId).subscribe({
              next: (address) => {
                branch.address = address;
              },
              error: () => {
                // If address fetch fails, branch still displays with just addressId
                branch.address = null;
              }
            });
          }
        });
      },
      error: () => {
        this.branches = [];
      }
    });
  }

  closeBranchesModal(): void {
    this.showBranchesModal = false;
    this.selectedVendor = null;
    this.branches = [];
  }
}

