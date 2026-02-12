import {useEffect, useState} from 'react';
import Header from '../components/layout/Header';
import MenuList from '../components/menu/MenuList';
import {getMenuItems} from '../services/menuService.ts';
import type {MenuItem} from '../types/MenuItem';
import './CustomerMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";
import { Button, Badge } from 'react-bootstrap';

const CustomerMenuPage = () => {
    const [items, setItems] = useState<MenuItem[]>([]);
    const [basket, setBasket] = useState<MenuItem[]>([]);
    const handleAddToBasket = (item: MenuItem, quantity: number) => {
        // We still keep the basket array for future use, but add the quantity logic
        setBasket(prev => [...prev, ...Array(quantity).fill(item)]);

    };

    useEffect(() => {
        getMenuItems()
            .then(data => setItems(data.filter(i => i.available)))
            .catch(console.error);
    }, []);

    return (<div className="customer-menu-page">
        <SideNav/>

        <main className="customer-menu-content">
            <div className="d-flex justify-content-between align-items-start mb-4">
                <Header
                    title="Menu"
                    subtitle="Please inform staff of any allergies"
                />

                <Button
                    variant="primary"
                    className="d-flex align-items-center gap-2 px-4 py-2 shadow-sm"
                    style={{ cursor: 'default' }} // Makes it look non-clickable since there's no logic
                >
                    <span>🛒</span>
                    Order Summary
                    <Badge bg="light" text="dark" pill>
                        {basket.length}
                    </Badge>
                </Button>
            </div>

            {/* Only show available items */}
            <MenuList
                items={items.filter(item => item.available)}
                setItems={() => {
                }}
                readonly
                onAddToBasket={handleAddToBasket}
            />
        </main>
    </div>);
};

export default CustomerMenuPage;